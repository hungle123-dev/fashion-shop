"""Vẽ ảnh mẫu cho dữ liệu dev (FS-13b).

Đọc backend/src/main/resources/sample/catalog-products.json (cùng file SampleProductJob dùng), mỗi màu vẽ 2 ảnh
WebP 1200x1600 vào frontend/apps/storefront/public/sample/<image>-1.webp, <image>-2.webp:
  - ảnh 1: cả sản phẩm, nền sáng;
  - ảnh 2: cận cảnh (phóng to phần trên), nền đậm hơn.

Ảnh tự vẽ bằng hình khối (áo, quần, giày, đầm), không dùng ảnh hay logo của ai (BRD ASM-05).
Chạy lại khi sửa file JSON:  python scripts/gen-sample-images.py   (cần Pillow: pip install pillow)
"""

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
SAMPLE_FILE = ROOT / "backend/src/main/resources/sample/catalog-products.json"
OUT_DIR = ROOT / "frontend/apps/storefront/public/sample"

# Khớp SampleProductJob.IMAGE_WIDTH, IMAGE_HEIGHT, IMAGES_PER_VARIANT
WIDTH, HEIGHT = 1200, 1600
QUALITY = 85  # như ảnh tải lên thật (SRS-CAT-17)


def hex_to_rgb(value):
    value = value.lstrip("#")
    return tuple(int(value[i:i + 2], 16) for i in (0, 2, 4))


def shade(rgb, factor):
    """factor < 1 làm tối, > 1 làm sáng."""
    if factor < 1:
        return tuple(int(c * factor) for c in rgb)
    return tuple(int(c + (255 - c) * (factor - 1)) for c in rgb)


def is_light(rgb):
    return sum(rgb) / 3 > 170


# Mỗi hình là danh sách đa giác trên lưới 1200x1600, vẽ bằng màu biến thể, viền tối hơn một chút.
SHAPES = {
    "tshirt": [[(330, 360), (500, 300), (560, 360), (640, 360), (700, 300), (870, 360), (1010, 560),
                (880, 640), (830, 580), (830, 1260), (370, 1260), (370, 580), (320, 640), (190, 560)]],
    "shirt": [[(360, 340), (520, 290), (600, 380), (680, 290), (840, 340), (930, 1150), (850, 1170),
               (800, 620), (800, 1280), (400, 1280), (400, 620), (350, 1170), (270, 1150)]],
    "shorts": [[(340, 520), (860, 520), (900, 1100), (640, 1100), (600, 760), (560, 1100), (300, 1100)]],
    "dress": [[(470, 300), (530, 300), (600, 360), (670, 300), (730, 300), (760, 560), (720, 700),
               (940, 1300), (260, 1300), (480, 700), (440, 560)]],
    "shoe": [[(220, 980), (300, 760), (420, 720), (560, 820), (760, 900), (960, 960), (1000, 1060),
              (980, 1120), (230, 1120)]],
}

# Chi tiết phụ: đường kẻ (cổ áo, cạp quần, đế giày) để hình đỡ phẳng.
DETAILS = {
    "tshirt": [[(500, 300), (600, 390), (700, 300)]],
    "shirt": [[(600, 380), (600, 1280)]],
    "shorts": [[(340, 580), (860, 580)]],
    "dress": [[(440, 560), (760, 560)]],
    "shoe": [[(230, 1060), (990, 1060)], [(420, 760), (480, 860)], [(500, 790), (560, 880)]],
}


def draw_product(shape, color, background, zoom):
    image = Image.new("RGB", (WIDTH, HEIGHT), background)
    draw = ImageDraw.Draw(image)
    outline = shade(color, 0.6) if is_light(color) else shade(color, 1.35)
    for polygon in SHAPES[shape]:
        draw.polygon(polygon, fill=color, outline=outline, width=8)
    for line in DETAILS[shape]:
        draw.line(line, fill=outline, width=10, joint="curve")
    if zoom:
        # Cận cảnh: lấy nửa trên giữa ảnh rồi phóng về đủ khung
        box = (WIDTH // 6, HEIGHT // 6, WIDTH * 5 // 6, HEIGHT * 2 // 3)
        image = image.crop(box).resize((WIDTH, HEIGHT), Image.Resampling.LANCZOS)
    return image


def main():
    products = json.loads(SAMPLE_FILE.read_text(encoding="utf-8"))
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    expected = set()
    for product in products:
        shape = product["shape"]
        if shape not in SHAPES:
            sys.exit(f"Không có hình '{shape}' cho {product['name']}")
        for variant in product["variants"]:
            color = hex_to_rgb(variant["colorHex"])
            light_bg = (236, 233, 228) if not is_light(color) else (205, 210, 214)
            dark_bg = shade(light_bg, 0.85)
            for number, (background, zoom) in enumerate([(light_bg, False), (dark_bg, True)], start=1):
                name = f"{variant['image']}-{number}.webp"
                draw_product(shape, color, background, zoom).save(OUT_DIR / name, "WEBP", quality=QUALITY)
                expected.add(name)
    # Xoá ảnh không còn trong JSON, để thư mục khớp đúng dữ liệu mẫu
    for stale in OUT_DIR.glob("*.webp"):
        if stale.name not in expected:
            stale.unlink()
    print(f"Đã vẽ {len(expected)} ảnh vào {OUT_DIR.relative_to(ROOT)}")


if __name__ == "__main__":
    main()

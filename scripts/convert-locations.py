#!/usr/bin/env python3
"""Chuyển dữ liệu đơn vị hành chính sang file nạp của module location (SRS-LOC-01, FS-20).

Nguồn: file vn_only_simplified_json_generated_data_vn_units.json của
github.com/ThangLeQuoc/vietnamese-provinces-database (MIT), bản chuyển sang máy đọc được của Quyết định
19/2025/QĐ-TTg (danh mục và mã số đơn vị hành chính) cùng các nghị quyết sửa đổi sau đó.

Dùng:
  python scripts/convert-locations.py <file nguồn> --version 2026-09-20 --source "<nguồn>" \
      --out backend/src/main/resources/seed/locations/2026-09-20.json

Mỗi lần dữ liệu đổi: tải file nguồn ở một commit cố định, chạy script với version mới (yyyy-MM-dd, lớn hơn bản cũ),
đổi shop.location.dataset trong application.yml. Backend tự nạp lại lúc khởi động. Chỉ dùng thư viện chuẩn.
"""
import argparse
import datetime
import json
import pathlib
import re
import sys

PROVINCE_CODE = re.compile(r"\d{2}")
WARD_CODE = re.compile(r"\d{5}")
MAX_NAME = 100     # cột name varchar(100)
MAX_SOURCE = 300   # cột dataset_version.source varchar(300)


def fail(message: str) -> None:
    sys.exit("Lỗi dữ liệu: " + message)


def convert(raw: list) -> list:
    provinces, province_codes, ward_codes = [], set(), set()
    for province in raw:
        code, name = province["Code"], province["FullName"].strip()
        if not PROVINCE_CODE.fullmatch(code) or code in province_codes:
            fail(f"mã tỉnh sai hoặc trùng: {code}")
        if not name or len(name) > MAX_NAME:
            fail(f"tên tỉnh {code} rỗng hoặc quá {MAX_NAME} ký tự")
        province_codes.add(code)
        wards = []
        for ward in province["Wards"]:
            ward_code, ward_name = ward["Code"], ward["FullName"].strip()
            if not WARD_CODE.fullmatch(ward_code) or ward_code in ward_codes:
                fail(f"mã xã sai hoặc trùng: {ward_code}")
            if ward["ProvinceCode"] != code:
                fail(f"xã {ward_code} ghi tỉnh {ward['ProvinceCode']} nhưng nằm trong tỉnh {code}")
            if not ward_name or len(ward_name) > MAX_NAME:
                fail(f"tên xã {ward_code} rỗng hoặc quá {MAX_NAME} ký tự")
            ward_codes.add(ward_code)
            wards.append({"code": ward_code, "name": ward_name})
        provinces.append({"code": code, "name": name, "wards": wards})
    return provinces


def write(out: pathlib.Path, version: str, source: str, provinces: list) -> None:
    """Mỗi xã một dòng: file vài nghìn dòng nhưng diff giữa hai phiên bản đọc được."""
    dump = lambda value: json.dumps(value, ensure_ascii=False)
    lines = ["{", f'  "version": {dump(version)},', f'  "source": {dump(source)},', '  "provinces": [']
    for i, province in enumerate(provinces):
        lines.append(f'    {{ "code": {dump(province["code"])}, "name": {dump(province["name"])}, "wards": [')
        wards = province["wards"]
        for j, ward in enumerate(wards):
            lines.append("      " + dump(ward) + ("," if j < len(wards) - 1 else ""))
        lines.append("    ] }" + ("," if i < len(provinces) - 1 else ""))
    lines += ["  ]", "}"]
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")


def main() -> None:
    p = argparse.ArgumentParser()
    p.add_argument("input", type=pathlib.Path)
    p.add_argument("--version", required=True, help="yyyy-MM-dd, lớn hơn phiên bản đang nạp")
    p.add_argument("--source", required=True, help=f"văn bản và nơi lấy dữ liệu, tối đa {MAX_SOURCE} ký tự")
    p.add_argument("--out", required=True, type=pathlib.Path)
    a = p.parse_args()
    datetime.date.fromisoformat(a.version)
    if not a.source.strip() or len(a.source) > MAX_SOURCE:
        fail(f"source rỗng hoặc quá {MAX_SOURCE} ký tự")
    provinces = convert(json.loads(a.input.read_text(encoding="utf-8")))
    write(a.out, a.version, a.source.strip(), provinces)
    ward_count = sum(len(province["wards"]) for province in provinces)
    print(f"Đã ghi {a.out}: {len(provinces)} tỉnh, {ward_count} xã")


if __name__ == "__main__":
    main()

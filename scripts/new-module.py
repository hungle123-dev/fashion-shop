#!/usr/bin/env python3
"""Sinh khung module và context backend theo SRS 12 mục 2 (SRS-CODE-35).

Dùng:
  python scripts/new-module.py <module> --context <context> [--deps catalog,inventory]   # module mới + context đầu
  python scripts/new-module.py <module> --context <context>                              # thêm context vào module

Sinh 10 gói mặc định của một context, mỗi gói một package-info (@NullMarked); ba gói công khai có thêm
@NamedInterface (SRS-CODE-05). Gói persistence, mapper, event, scheduler, config, uidto tạo tay khi dùng tới, nhớ
thêm package-info @NullMarked (SRS-CODE-03, ARCH-22). Không dùng cho common. Khi khuôn ở SRS 12 mục 2 đổi, sửa
script này trong cùng commit.
"""
import argparse
import datetime
import os
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
JAVA = ROOT / "backend/src/main/java/com/fashionshop"
TEST = ROOT / "backend/src/test/java/com/fashionshop"
MIGRATION = ROOT / "backend/src/main/resources/db/migration"

# Gói mặc định của một context -> vai trò named interface (None nếu là nội bộ)
CONTEXT_PACKAGES = {
    "domain/model": None,
    "domain/valueobject": None,
    "domain/event": "event",
    "domain/exception": None,
    "application/port/driving": "driving",
    "application/port/driven": None,
    "application/service": None,
    "application/dto": "dto",
    "infrastructure/restapi": None,
    "infrastructure/adapter": None,
}


def pkg(*parts: str) -> str:
    return ".".join(["com.fashionshop", *[p.replace("/", ".") for p in parts if p]])


def write(path: pathlib.Path, text: str) -> None:
    if path.exists():
        sys.exit(f"Đã có {path.relative_to(ROOT)}, dừng để không ghi đè.")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8", newline="\n")
    print("  +", path.relative_to(ROOT))


def package_info(package: str, named_interface: str | None) -> str:
    if named_interface is None:
        return f"@NullMarked\npackage {package};\n\nimport org.jspecify.annotations.NullMarked;\n"
    return (f'@NamedInterface("{named_interface}")\n@NullMarked\npackage {package};\n\n'
            "import org.jspecify.annotations.NullMarked;\nimport org.springframework.modulith.NamedInterface;\n")


def create_module(module: str, deps: list[str]) -> None:
    cls = module.capitalize()
    allowed = ", ".join(['"common"'] + [f'"{d} :: *"' for d in deps])
    write(JAVA / module / "package-info.java", f"""/** Module {module}. Phụ thuộc phải khớp SAD 6.2 (SRS-CODE-04). */
@ApplicationModule(displayName = "{cls}", allowedDependencies = {{{allowed}}})
@NullMarked
package {pkg(module)};

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;
""")
    if (MIGRATION / module).exists():
        print(f"  = Đã có thư mục migration {module}, không sinh migration tạo schema.")
    else:
        stamp = datetime.datetime.now().strftime("%Y%m%d%H%M")
        write(MIGRATION / module / f"V{stamp}__tao_schema_{module}.sql", f"CREATE SCHEMA IF NOT EXISTS {module};\n")
        print(f"  ! Migration tiếp theo của {module} phải có thời điểm lớn hơn {stamp} (Flyway cấm trùng version).")
    write(TEST / module / f"{cls}ModuleIT.java", f"""package {pkg(module)};

import com.fashionshop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;

@ApplicationModuleTest(extraIncludes = "common")  // bean Clock, IdGenerator, DomainEventPublisher (SRS 12 mục 12)
@Import(TestcontainersConfiguration.class)
class {cls}ModuleIT {{

    @Test
    void module_khoi_dong_duoc() {{}}
}}
""")


def create_context(module: str, context: str) -> None:
    if (JAVA / module / context).exists():
        sys.exit(f"Context {module}.{context} đã có.")
    for sub, role in CONTEXT_PACKAGES.items():
        named = f"{context}-{role}" if role else None
        write(JAVA / module / context / sub / "package-info.java", package_info(pkg(module, context, sub), named))


def main() -> None:
    p = argparse.ArgumentParser()
    p.add_argument("module")
    p.add_argument("--context", required=True, help="tên context con (SRS-CODE-36)")
    p.add_argument("--deps", default="", help="module phụ thuộc, cách nhau dấu phẩy (khớp SAD 6.2), chỉ khi tạo module")
    a = p.parse_args()
    for name in (a.module, a.context):
        if not re.fullmatch(r"[a-z]+", name):
            sys.exit("Tên module, context chỉ gồm chữ thường a-z.")
    if a.module == "common" or a.context in ("shared", "common"):
        sys.exit("Không dùng script cho common, và không đặt context tên shared/common (SRS 12 SRS-CODE-01, 35).")
    deps = [d.strip() for d in a.deps.split(",") if d.strip()]
    if (JAVA / a.module).exists():
        if deps:
            sys.exit("Module đã có: sửa allowedDependencies trong package-info.java của module, không dùng --deps.")
    else:
        create_module(a.module, deps)
    create_context(a.module, a.context)

    # Định dạng file vừa sinh theo Palantir (FMT-01) thay vì đoán cách nó xuống dòng
    backend = ROOT / "backend"
    mvnw = str(backend / ("mvnw.cmd" if os.name == "nt" else "mvnw"))
    files = f".*fashionshop.{a.module}.*java"  # "." khớp cả / và \
    subprocess.run([mvnw, "-q", "-B", "spotless:apply", f"-DspotlessFiles={files}"], cwd=backend, check=True)
    print("Xong. Bước tiếp: viết domain, use case; chạy ./mvnw test (ARCH-01..23).")


if __name__ == "__main__":
    main()

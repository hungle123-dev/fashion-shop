#!/usr/bin/env python3
"""Sinh khung module backend theo SRS 12 mục 2.1 (đầy đủ) hoặc mục 15 (--crud). SRS-CODE-35.

Dùng:  python scripts/new-module.py <ten-module> [--crud] [--deps catalog,inventory]
Khi khuôn ở SRS 12 mục 2 hoặc 15 đổi, sửa script này trong cùng commit.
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

FULL = ["domain", "application/port/in", "application/port/out", "application/service",
        "adapter/in/web", "adapter/in/module", "adapter/out/persistence"]
CRUD = ["core", "adapter/in/web", "adapter/in/module", "adapter/out/persistence"]


def pkg(module: str, sub: str = "") -> str:
    return "com.fashionshop." + module + ("." + sub.replace("/", ".") if sub else "")


def write(path: pathlib.Path, text: str) -> None:
    if path.exists():
        sys.exit(f"Đã có {path.relative_to(ROOT)}, dừng để không ghi đè.")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8", newline="\n")
    print("  +", path.relative_to(ROOT))


def main() -> None:
    p = argparse.ArgumentParser()
    p.add_argument("name")
    p.add_argument("--crud", action="store_true", help="module CRUD đơn giản (SRS 12 mục 15)")
    p.add_argument("--deps", default="", help="module phụ thuộc, cách nhau dấu phẩy (khớp SAD 6.2)")
    a = p.parse_args()
    if not re.fullmatch(r"[a-z]+", a.name):
        sys.exit("Tên module chỉ gồm chữ thường a-z.")
    if (JAVA / a.name).exists():
        sys.exit(f"Module {a.name} đã có.")
    deps = ['"shared"'] + [f'"{d.strip()} :: api"' for d in a.deps.split(",") if d.strip()]
    cls = a.name.capitalize()

    write(JAVA / a.name / "package-info.java", f"""/** Module {a.name}. Phụ thuộc phải khớp SAD 6.2 (SRS-CODE-04). */
@ApplicationModule(displayName = "{cls}", allowedDependencies = {{{", ".join(deps)}}})
@NullMarked
package {pkg(a.name)};

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;
""")
    for sub, iface in (("api", "api"), ("api/events", "events")):
        write(JAVA / a.name / sub / "package-info.java", f"""@NamedInterface("{iface}")
@NullMarked
package {pkg(a.name, sub)};

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.NamedInterface;
""")
    for sub in (CRUD if a.crud else FULL):
        write(JAVA / a.name / sub / "package-info.java", f"""@NullMarked
package {pkg(a.name, sub)};

import org.jspecify.annotations.NullMarked;
""")
    stamp = datetime.datetime.now().strftime("%Y%m%d%H%M")
    write(MIGRATION / a.name / f"V{stamp}__tao_schema_{a.name}.sql", f"CREATE SCHEMA {a.name};\n")
    write(TEST / a.name / f"{cls}ModuleIT.java", f"""package {pkg(a.name)};

import com.fashionshop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;

@ApplicationModuleTest
@Import(TestcontainersConfiguration.class)
class {cls}ModuleIT {{

    @Test
    void module_khoi_dong_duoc() {{}}
}}
""")
    # Định dạng file vừa sinh theo Palantir (FMT-01) thay vì đoán cách nó xuống dòng
    backend = ROOT / "backend"
    mvnw = str(backend / ("mvnw.cmd" if os.name == "nt" else "mvnw"))
    files = f".*fashionshop.{a.name}.*java"  # "." khớp cả / và \
    subprocess.run([mvnw, "-q", "-B", "spotless:apply", f"-DspotlessFiles={files}"], cwd=backend, check=True)
    print("Xong. Bước tiếp: viết domain/use case, rồi chạy ./mvnw test (ARCH-01..16).")


if __name__ == "__main__":
    main()

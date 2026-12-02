package com.fashionshop.location.division.fixtures;

import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand;
import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand.ProvinceInput;
import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand.WardInput;
import com.fashionshop.location.division.domain.valueobject.Province;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.Ward;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.util.List;

/** Dữ liệu thử cho context {@code location.division} (SRS-TST-02). Mã, tên lấy từ dữ liệu thật để dễ đọc. */
public final class DivisionFixtures {

    public static final String SOURCE = "Dữ liệu thử";

    private DivisionFixtures() {}

    public static Province province(String code, String name, int sortOrder) {
        return new Province(new ProvinceCode(code), name, sortOrder);
    }

    public static Ward ward(String code, String provinceCode, String name, boolean active) {
        return new Ward(new WardCode(code), new ProvinceCode(provinceCode), name, active);
    }

    public static ProvinceInput provinceInput(String code, String name, WardInput... wards) {
        return new ProvinceInput(code, name, List.of(wards));
    }

    public static WardInput wardInput(String code, String name) {
        return new WardInput(code, name);
    }

    public static LoadDivisionDatasetCommand command(String version, ProvinceInput... provinces) {
        return new LoadDivisionDatasetCommand(version, SOURCE, List.of(provinces));
    }

    /** Hai tỉnh, bốn phường: cùng nội dung với {@code seed/locations/test-v1.json}. */
    public static LoadDivisionDatasetCommand version1() {
        return command(
                "2026-01-01",
                provinceInput(
                        "01",
                        "Thành phố Hà Nội",
                        wardInput("00004", "Phường Ba Đình"),
                        wardInput("00008", "Phường Ngọc Hà")),
                provinceInput(
                        "79",
                        "Thành phố Hồ Chí Minh",
                        wardInput("26734", "Phường Sài Gòn"),
                        wardInput("26743", "Phường Bến Thành")));
    }
}

package com.fashionshop.location.division.application.dto;

import com.fashionshop.common.domain.usecase.Command;
import java.util.List;

/**
 * Nội dung một file đơn vị hành chính, dữ liệu thô (SRS-LOC-01). Service đổi sang {@code DivisionDataset} và kiểm hợp
 * lệ trước khi ghi.
 *
 * @param version dạng {@code yyyy-MM-dd}
 * @param provinces theo thứ tự hiển thị
 */
public record LoadDivisionDatasetCommand(String version, String source, List<ProvinceInput> provinces)
        implements Command {

    public LoadDivisionDatasetCommand {
        provinces = List.copyOf(provinces);
    }

    public record ProvinceInput(String code, String name, List<WardInput> wards) {

        public ProvinceInput {
            wards = List.copyOf(wards);
        }
    }

    public record WardInput(String code, String name) {}
}

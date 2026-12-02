package com.fashionshop.location.division.infrastructure.scheduler;

import com.fashionshop.location.division.application.dto.DivisionDatasetLoadView;
import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand;
import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand.ProvinceInput;
import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand.WardInput;
import com.fashionshop.location.division.application.port.driving.LoadDivisionDatasetUseCase;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Nạp file đơn vị hành chính lúc khởi động, ở <b>mọi</b> profile (SRS-LOC-01): đây là dữ liệu thật mà checkout cần,
 * không phải dữ liệu mẫu. File nằm trong classpath ({@code shop.location.dataset}) nên có sẵn trong jar, không cần
 * mount thư mục khi chạy bằng Docker.
 *
 * <p>File sai (mã trùng, tên rỗng, thiếu tỉnh đang có) thì use case ném lỗi và ứng dụng <b>không khởi động</b>:
 * thà dừng còn hơn chạy với danh sách địa chỉ sai. Một giao dịch, nên database giữ nguyên bản cũ.
 *
 * <p>Nằm ở {@code scheduler} vì chạy theo vòng đời ứng dụng (SRS-CODE-22); là adapter phía vào nên chỉ gọi port
 * {@code driving}.
 */
@Component
// Trước các job dữ liệu mẫu ở profile dev (@Order 1 trở đi); không job nào phụ thuộc nhau
@Order(0)
class DivisionDatasetJob implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DivisionDatasetJob.class);

    private final LoadDivisionDatasetUseCase loadDataset;
    private final JsonMapper jsonMapper;
    private final Resource dataset;

    DivisionDatasetJob(
            LoadDivisionDatasetUseCase loadDataset,
            JsonMapper jsonMapper,
            @Value("${shop.location.dataset}") Resource dataset) {
        this.loadDataset = loadDataset;
        this.jsonMapper = jsonMapper;
        this.dataset = dataset;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        DivisionDatasetLoadView result = loadDataset.execute(readCommand());
        if (result.loaded()) {
            log.info(
                    "Đã nạp đơn vị hành chính {}: {} tỉnh, {} phường, tắt {} phường",
                    result.version(),
                    result.provinceCount(),
                    result.wardCount(),
                    result.deactivatedWardCount());
        } else {
            log.info("Đơn vị hành chính {} đã nạp từ trước, bỏ qua", result.version());
        }
    }

    LoadDivisionDatasetCommand readCommand() throws IOException {
        DatasetFile file;
        try (InputStream in = dataset.getInputStream()) {
            file = jsonMapper.readValue(in, DatasetFile.class);
        }
        return new LoadDivisionDatasetCommand(
                file.version(),
                file.source(),
                file.provinces().stream()
                        .map(province -> new ProvinceInput(
                                province.code(),
                                province.name(),
                                province.wards().stream()
                                        .map(ward -> new WardInput(ward.code(), ward.name()))
                                        .toList()))
                        .toList());
    }

    /** Định dạng file {@code seed/locations/<version>.json}, sinh bằng {@code scripts/convert-locations.py}. */
    record DatasetFile(String version, String source, List<ProvinceFile> provinces) {}

    record ProvinceFile(String code, String name, List<WardFile> wards) {}

    record WardFile(String code, String name) {}
}

package com.fashionshop.location.division.application.service;

import com.fashionshop.location.division.application.dto.DivisionDatasetLoadView;
import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand;
import com.fashionshop.location.division.application.port.driven.DivisionDatasetPort;
import com.fashionshop.location.division.application.port.driving.LoadDivisionDatasetUseCase;
import com.fashionshop.location.division.domain.valueobject.DatasetVersion;
import com.fashionshop.location.division.domain.valueobject.DivisionDataset;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.time.Clock;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nạp file đơn vị hành chính trong một giao dịch (SRS-LOC-01):
 *
 * <ol>
 *   <li>Kiểm toàn bộ file ({@link DivisionDataset}) trước khi ghi: file sai thì không ghi dòng nào.
 *   <li>Khoá bảng phiên bản rồi mới đọc phiên bản lớn nhất, để hai bản backend cùng khởi động không cùng nạp.
 *   <li>File không mới hơn thì dừng: khởi động lại không ghi gì.
 *   <li>Thêm, sửa tỉnh và phường; tắt phường không còn trong file, không xoá; ghi phiên bản.
 * </ol>
 *
 * <p>Không phát sự kiện: dữ liệu tham chiếu, chưa module nào cần biết lúc nó đổi.
 */
@Service
class LoadDivisionDatasetService implements LoadDivisionDatasetUseCase {

    private static final Logger log = LoggerFactory.getLogger(LoadDivisionDatasetService.class);

    private final DivisionDatasetPort datasets;
    private final Clock clock;

    LoadDivisionDatasetService(DivisionDatasetPort datasets, Clock clock) {
        this.datasets = datasets;
        this.clock = clock;
    }

    @Override
    @Transactional
    public DivisionDatasetLoadView execute(LoadDivisionDatasetCommand command) {
        DivisionDataset dataset = toDataset(command);
        datasets.lockVersions();
        Optional<DatasetVersion> latest = datasets.latestVersion();
        if (latest.isPresent() && !dataset.version().isNewerThan(latest.get())) {
            return new DivisionDatasetLoadView(dataset.version().text(), false, 0, 0, 0);
        }
        Set<ProvinceCode> missing = dataset.missingFrom(datasets.provinceCodes());
        if (!missing.isEmpty()) {
            throw new IllegalStateException(
                    "File đơn vị hành chính " + dataset.version().text()
                            + " thiếu tỉnh đang có trong database, không tắt hay xoá được tỉnh: "
                            + missing.stream().map(ProvinceCode::value).sorted().toList());
        }
        datasets.upsertProvinces(dataset.provinces());
        datasets.upsertWards(dataset.wards());
        int deactivated = datasets.deactivateWardsNotIn(dataset.wardCodes());
        if (deactivated > 0) {
            log.warn(
                    "Đã tắt {} phường không còn trong file {}",
                    deactivated,
                    dataset.version().text());
        }
        datasets.recordVersion(dataset.version(), dataset.source(), clock.instant());
        return new DivisionDatasetLoadView(
                dataset.version().text(),
                true,
                dataset.entries().size(),
                dataset.wardCodes().size(),
                deactivated);
    }

    /** Mã sai định dạng, tên rỗng, phiên bản sai dạng: constructor của value object ném {@code IllegalArgumentException}. */
    private static DivisionDataset toDataset(LoadDivisionDatasetCommand command) {
        return new DivisionDataset(
                DatasetVersion.parse(command.version()),
                command.source(),
                command.provinces().stream()
                        .map(province -> new DivisionDataset.ProvinceEntry(
                                new ProvinceCode(province.code()),
                                province.name(),
                                province.wards().stream()
                                        .map(ward ->
                                                new DivisionDataset.WardEntry(new WardCode(ward.code()), ward.name()))
                                        .collect(Collectors.toList())))
                        .toList());
    }
}

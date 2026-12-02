package com.fashionshop.location.division.infrastructure.restapi;

import com.fashionshop.location.division.application.port.driving.DivisionQueryUseCase;
import com.fashionshop.location.division.infrastructure.restapi.uidto.response.ProvinceResponse;
import com.fashionshop.location.division.infrastructure.restapi.uidto.response.WardResponse;
import java.time.Duration;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Đơn vị hành chính cho ô chọn địa chỉ (02-catalog mục 9). Khách chưa đăng nhập gọi được ({@code GET /api/v1/**}).
 * Dữ liệu chỉ đổi khi deploy file mới, nên trình duyệt và proxy giữ một ngày.
 */
@RestController
@RequestMapping("/api/v1/locations")
class LocationController {

    private static final CacheControl ONE_DAY =
            CacheControl.maxAge(Duration.ofDays(1)).cachePublic();

    private final DivisionQueryUseCase divisionQuery;

    LocationController(DivisionQueryUseCase divisionQuery) {
        this.divisionQuery = divisionQuery;
    }

    @GetMapping("/provinces")
    ResponseEntity<List<ProvinceResponse>> provinces() {
        return ResponseEntity.ok()
                .cacheControl(ONE_DAY)
                .body(divisionQuery.provinces().stream()
                        .map(ProvinceResponse::from)
                        .toList());
    }

    /** Không kiểm định dạng {@code code} ở đây: mã sai cũng là "không có tỉnh này", 404 chứ không phải 400. */
    @GetMapping("/provinces/{code}/wards")
    ResponseEntity<List<WardResponse>> wards(@PathVariable String code) {
        return ResponseEntity.ok()
                .cacheControl(ONE_DAY)
                .body(divisionQuery.wards(code).stream().map(WardResponse::from).toList());
    }
}

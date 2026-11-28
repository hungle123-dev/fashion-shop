package com.fashionshop.settings.setting.infrastructure.adapter;

import com.fashionshop.settings.setting.application.port.driven.SettingRepositoryPort;
import com.fashionshop.settings.setting.domain.model.Setting;
import com.fashionshop.settings.setting.infrastructure.mapper.SettingMapper;
import com.fashionshop.settings.setting.infrastructure.persistence.repository.SettingJdbcRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
class SettingPersistenceAdapter implements SettingRepositoryPort {

    /** Tên cache, thời hạn 30 giây khai ở {@code spring.cache} trong application.yml (01-quy-uoc-chung mục 9). */
    static final String CACHE = "settings";

    private final SettingJdbcRepository repository;

    SettingPersistenceAdapter(SettingJdbcRepository repository) {
        this.repository = repository;
    }

    /**
     * Cache cả danh sách dưới một khoá: mười dòng, mọi lần đọc dùng chung. Cache ở adapter vì {@code application} không
     * được dùng Spring cache (luật 2, SRS 12 mục 15). Đối tượng trong cache dùng chung giữa các luồng, nên
     * {@link Setting} phải bất biến; FS-53 đổi giá trị bằng cách tạo đối tượng mới và xoá cache ({@code @CacheEvict}).
     */
    @Override
    @Cacheable(cacheNames = CACHE, key = "'all'")
    public List<Setting> findAll() {
        return repository.findAll().stream()
                .map(SettingMapper::toDomain)
                .flatMap(Optional::stream)
                .toList();
    }
}

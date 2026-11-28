package com.fashionshop.settings.setting.infrastructure.persistence.repository;

import com.fashionshop.settings.setting.infrastructure.persistence.entity.SettingJdbcEntity;
import org.springframework.data.repository.ListCrudRepository;

/** Chỉ {@code SettingPersistenceAdapter} dùng. Tên đơn phải duy nhất toàn ứng dụng (ARCH-23). */
public interface SettingJdbcRepository extends ListCrudRepository<SettingJdbcEntity, String> {}

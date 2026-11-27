package com.fashionshop.settings.adapter.out.persistence;

import com.fashionshop.settings.core.SettingKey;
import com.fashionshop.settings.core.SettingRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class JdbcSettingRepository implements SettingRepository {

    private final SettingRecordRepository records;

    JdbcSettingRepository(SettingRecordRepository records) {
        this.records = records;
    }

    @Override
    public Optional<String> findValue(SettingKey key) {
        return records.findById(key.code()).map(SettingRecord::value);
    }
}

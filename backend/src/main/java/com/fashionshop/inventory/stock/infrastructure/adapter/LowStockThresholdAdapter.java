package com.fashionshop.inventory.stock.infrastructure.adapter;

import com.fashionshop.inventory.stock.application.port.driven.LowStockThresholdPort;
import com.fashionshop.settings.setting.application.port.driving.SettingQueryUseCase;
import org.springframework.stereotype.Component;

/** Đọc {@code CFG-INV-LOW-STOCK} qua settings (SRS-CODE-37). Settings cache 30 giây nên gọi mỗi lần không tốn. */
@Component
class LowStockThresholdAdapter implements LowStockThresholdPort {

    static final String CODE = "CFG-INV-LOW-STOCK";

    private final SettingQueryUseCase settings;

    LowStockThresholdAdapter(SettingQueryUseCase settings) {
        this.settings = settings;
    }

    @Override
    public int lowStockThreshold() {
        // Khoảng 0 – 100 do settings kiểm khi lưu (01-quy-uoc-chung mục 9), ép kiểu không tràn
        return Math.toIntExact(settings.get(CODE).value());
    }
}

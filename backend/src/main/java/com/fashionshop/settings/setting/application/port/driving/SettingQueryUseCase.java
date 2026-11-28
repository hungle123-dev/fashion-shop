package com.fashionshop.settings.setting.application.port.driving;

import com.fashionshop.settings.setting.application.dto.SettingView;

/**
 * Đọc cấu hình {@code CFG-} (01-quy-uoc-chung mục 9). Module khác không gọi thẳng mà khai port riêng (ví dụ
 * {@code ShippingSettingsPort} của ordering), adapter của họ gọi use case này (SRS-CODE-37).
 */
public interface SettingQueryUseCase {

    /**
     * Giá trị hiện tại, có thể cũ tối đa 30 giây (cache). Đơn đã đặt không phụ thuộc vì đơn chụp lại giá trị đã dùng
     * (SRS-GEN-14).
     *
     * @param code mã đầy đủ, ví dụ {@code CFG-INV-LOW-STOCK}
     * @throws com.fashionshop.settings.setting.domain.exception.SettingNotFoundException mã không có trong danh mục
     */
    SettingView get(String code);
}

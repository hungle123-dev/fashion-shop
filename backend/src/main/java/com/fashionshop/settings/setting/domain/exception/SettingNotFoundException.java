package com.fashionshop.settings.setting.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/** Mã cấu hình không có trong danh mục {@code CFG-}. Module khác gặp lỗi này là gõ sai mã (lỗi lập trình). */
public class SettingNotFoundException extends DomainException {

    public SettingNotFoundException(String code) {
        super(ErrorCode.NOT_FOUND, "Không có cấu hình " + code);
    }
}

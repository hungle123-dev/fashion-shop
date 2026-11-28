package com.fashionshop.settings.setting.application.port.driven;

import com.fashionshop.settings.setting.domain.model.Setting;
import java.util.List;

/**
 * Kho cấu hình. Chỉ có {@code findAll}: mười dòng, đọc một lần rồi cache, nên không cần tìm theo từng mã. FS-53 thêm
 * {@code update}.
 */
public interface SettingRepositoryPort {

    /** Mọi cấu hình có dòng trong database. Có thể trả từ cache (tối đa 30 giây cũ): không sửa đối tượng trả về. */
    List<Setting> findAll();
}

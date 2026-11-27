package com.fashionshop.settings.core;

import java.util.Optional;

public interface SettingRepository {

    Optional<String> findValue(SettingKey key);
}

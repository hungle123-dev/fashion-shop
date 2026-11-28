/** Module settings. Phụ thuộc phải khớp SAD 6.2 (SRS-CODE-04). */
@ApplicationModule(
        displayName = "Settings",
        allowedDependencies = {"common"})
@NullMarked
package com.fashionshop.settings;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;

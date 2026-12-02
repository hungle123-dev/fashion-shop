/** Module location. Phụ thuộc phải khớp SAD 6.2 (SRS-CODE-04). */
@ApplicationModule(
        displayName = "Location",
        allowedDependencies = {"common"})
@NullMarked
package com.fashionshop.location;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;

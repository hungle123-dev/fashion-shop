/** Module catalog. Phụ thuộc phải khớp SAD 6.2 (SRS-CODE-04). */
@ApplicationModule(
        displayName = "Catalog",
        allowedDependencies = {"common"})
@NullMarked
package com.fashionshop.catalog;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;

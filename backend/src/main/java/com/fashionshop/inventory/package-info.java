/** Module inventory. Phụ thuộc phải khớp SAD 6.2 (SRS-CODE-04). */
@ApplicationModule(
        displayName = "Inventory",
        allowedDependencies = {"common", "catalog :: *", "settings :: *"})
@NullMarked
package com.fashionshop.inventory;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;

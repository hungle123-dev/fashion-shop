/**
 * Nền dùng chung (SRS 12 mục 2.4). OPEN: mọi gói con dùng được, nhưng module dùng nó vẫn phải khai {@code "common"}
 * trong allowedDependencies (SRS-CODE-06). Ranh giới bên trong do ArchUnit giữ (ARCH-04, ARCH-19).
 */
@ApplicationModule(displayName = "Common", type = ApplicationModule.Type.OPEN)
@NullMarked
package com.fashionshop.common;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;

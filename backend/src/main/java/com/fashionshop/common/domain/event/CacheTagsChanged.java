package com.fashionshop.common.domain.event;

import java.util.Set;

/** Sự kiện làm dữ liệu trên Storefront cũ đi; bên nghe gọi revalidate theo tag (SRS-GEN-30). */
public interface CacheTagsChanged extends DomainEvent {

    Set<String> cacheTags();
}

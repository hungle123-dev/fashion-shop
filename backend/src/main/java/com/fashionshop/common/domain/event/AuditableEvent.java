package com.fashionshop.common.domain.event;

import java.util.Map;

/**
 * Sự kiện cần ghi nhật ký quản trị (08-quan-tri SRS-ADM-13, 14). Module audit chỉ nghe interface này nên không phụ
 * thuộc module nào. {@code changes} chỉ gồm trường đã đổi và đã che trường nhạy cảm.
 */
public interface AuditableEvent extends DomainEvent {

    String action();

    String entityType();

    String entityId();

    String entityLabel();

    Map<String, Object> changes();
}

package com.fashionshop;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;

/**
 * Tên bean là tên đầy đủ của class: nhiều module có class trùng tên đơn ({@code StockAdapter} ở cart và ordering) mà
 * không phải thêm tiền tố (SRS 12 mục 4, "Tên bean").
 */
@SpringBootApplication(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@ConfigurationPropertiesScan
public class ShopApplication {

    public static void main(String[] args) {
        // Thời gian lưu UTC (SAD 8.1). Máy Windows có thể báo "Asia/Saigon", tên mà PostgreSQL 18 không nhận.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(ShopApplication.class, args);
    }
}

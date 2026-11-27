package com.fashionshop;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ShopApplication {

    public static void main(String[] args) {
        // Thời gian lưu UTC (SAD 8.1). Máy Windows có thể báo "Asia/Saigon", tên mà PostgreSQL 18 không nhận.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(ShopApplication.class, args);
    }
}

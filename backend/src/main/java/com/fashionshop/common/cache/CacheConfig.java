package com.fashionshop.common.cache;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Bật {@code @Cacheable} cho adapter của các module (cache là chuyện lưu trữ, đặt ở adapter, SRS 12 mục 15). Đặt ở đây
 * chứ không trên {@code ShopApplication}: slice test ({@code @DataJdbcTest}, {@code @WebMvcTest}) đọc annotation của
 * {@code ShopApplication} nhưng không nạp {@code CacheManager}, nên sẽ lỗi; class {@code @Configuration} thường thì slice
 * không quét.
 */
@Configuration(proxyBeanMethods = false)
@EnableCaching
class CacheConfig {}

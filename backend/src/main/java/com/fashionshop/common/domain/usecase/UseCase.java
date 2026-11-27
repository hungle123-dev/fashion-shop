package com.fashionshop.common.domain.usecase;

/** Use case lệnh trả kết quả. Lệnh gọi từ REST trả {@code …View} (SRS 12 mục 2.5). */
public interface UseCase<C extends Command, R> {

    R execute(C command);
}

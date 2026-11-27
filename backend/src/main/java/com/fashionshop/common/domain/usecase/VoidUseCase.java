package com.fashionshop.common.domain.usecase;

/** Use case lệnh không trả kết quả, ví dụ lệnh do listener sự kiện gọi. */
public interface VoidUseCase<C extends Command> {

    void execute(C command);
}

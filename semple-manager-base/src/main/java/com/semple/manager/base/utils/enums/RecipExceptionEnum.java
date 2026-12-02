package com.semple.manager.base.utils.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RecipExceptionEnum {
    SUCCESS(0, "success!"),
    INTERNAL_SERVER_ERROR(1, "服务器内部错误!");

    private final Integer code;
    private final String msg;
}

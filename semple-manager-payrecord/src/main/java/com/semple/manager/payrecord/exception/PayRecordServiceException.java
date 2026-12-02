package com.semple.manager.payrecord.exception;

import com.semple.manager.base.vo.enums.ExceptionEnum;

public class PayRecordServiceException extends RuntimeException  {

    private String code;


    /**
     * 服务自定义异常构造方法
     *
     * @param exceptionEnum 异常代码
     * @author aofaming
     * @date: 2023/2/22 14:24
     */
    public PayRecordServiceException(ExceptionEnum exceptionEnum) {
        super(exceptionEnum.getMsg());
        this.code = exceptionEnum.getCode();
    }

    /**
     * 服务自定义异常构造方法
     *
     * @param code 异常代码
     * @param message 异常信息
     * @author aofaming
     * @date 2023/2/22 14:22
     */
    public PayRecordServiceException(String code, String message) {
        super(message);
        this.code = code;
    }
}

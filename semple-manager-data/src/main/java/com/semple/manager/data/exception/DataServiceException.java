package com.semple.manager.data.exception;

import com.semple.manager.data.enums.ExceptionEnum;
import lombok.Data;

/**
 * @ClassName OutServiceException
 * @Description 业务异常
 * @Author aofaming
 * @Date 2023/12/4 18:09
 * @Version 1.0
 */
@Data
public class DataServiceException extends RuntimeException {


     private String code;


    /**
     * 服务自定义异常构造方法
     *
     * @param exceptionEnum 异常代码
     * @author aofaming
     * @date: 2023/2/22 14:24
     */
    public DataServiceException(ExceptionEnum exceptionEnum) {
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
    public DataServiceException(String code, String message) {
        super(message);
        this.code = code;
    }
}

package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AddCustomerPayAcctReqVo
 * @Description 添加打款账户请求vo
 * @Author aofaming
 * @Date 2024/7/26 11:50
 * @Version 1.0
 */
@Data
public class AddCustomerPayAcctReqVo implements Serializable {

    @NotBlank(message = "所属客户必填!")
    private String custId;


    @NotBlank(message = "客户类型必填!")
    private String bussinessType;

    @NotBlank(message = "账户名称必填!")
    private String name;

    private String reserveFundId;

    private String bankNo;

    private String bankName;

    private String bankCode;
}

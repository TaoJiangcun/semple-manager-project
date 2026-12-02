package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AddCustomerReserveAcctReqVo
 * @Description 添加备款账户请求vo
 * @Author aofaming
 * @Date 2024/7/26 18:15
 * @Version 1.0
 */
@Data
public class AddCustomerReserveAcctReqVo implements Serializable {


    //备款账户名称
    @NotBlank(message = "备款账户名称必填")
    private String name;

    //所属客户
    @NotBlank(message = "所属客户必填")
    private String custId;

    //账户类型
    @NotBlank(message = "账户类型必填")
    private String businessType;
}

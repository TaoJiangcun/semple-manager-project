package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName updateCustomerPayAcctReqVo
 * @Description 更新打款账户信息
 * @Author aofaming
 * @Date 2024/7/26 13:44
 * @Version 1.0
 */
@Data
public class UpdateCustomerPayAcctReqVo implements Serializable {


    @NotBlank(message = "账户名称必填!")
    private String name;

    private String bankNo;

    private String bankName;

    private String bankCode;

    private String custId;
}

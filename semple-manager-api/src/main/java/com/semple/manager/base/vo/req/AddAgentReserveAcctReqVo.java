package com.semple.manager.base.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.RequestHeader;

import java.io.Serializable;

/**
 * @ClassName AddCustomerReserveAcctReqVo
 * @Description 添加备款账户请求vo
 * @Author aofaming
 * @Date 2024/7/26 18:15
 * @Version 1.0
 */
@Data
public class AddAgentReserveAcctReqVo implements Serializable {


    //备款账户名称
    @NotBlank(message = "账户名称必填")
    private String name;

    //所属客户
    @NotNull(message = "所属代理商必填")
    private Long agentId;


    Long corporateId;
}

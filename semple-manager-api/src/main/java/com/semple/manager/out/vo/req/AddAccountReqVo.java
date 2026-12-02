package com.semple.manager.out.vo.req;


import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @ClassName AddAccountReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/4/1 17:28
 * @Version 1.0
 */
@Data
public class AddAccountReqVo implements Serializable {



    private String  accts;

    @NotBlank(message = "代理商类型不能为空")
    private String agentType;

    @NotBlank(message = "账户类型不能为空")
    private String acctType;
}

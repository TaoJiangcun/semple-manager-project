package com.semple.manager.out.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName DeleteAccountReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/4/1 18:01
 * @Version 1.0
 */
@Data
public class DeleteAccountReqVo implements Serializable {


    private List<String> list;

    @NotBlank(message = "代理商类型不能为空")
    private String agentType;

    @NotBlank(message = "账户类型不能为空")
    private String acctType;
}

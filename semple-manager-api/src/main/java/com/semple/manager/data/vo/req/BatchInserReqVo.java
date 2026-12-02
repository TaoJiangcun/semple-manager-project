package com.semple.manager.data.vo.req;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName BatchInserReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/5 10:44
 * @Version 1.0
 */
@Data
public class BatchInserReqVo implements Serializable {


    private String accts;

    // 每页条数
    @NotEmpty(message = "代理商类型不能为空")
    private String agentType;

    @NotEmpty(message = "账户类型不能为空")
    private String acctType;
}

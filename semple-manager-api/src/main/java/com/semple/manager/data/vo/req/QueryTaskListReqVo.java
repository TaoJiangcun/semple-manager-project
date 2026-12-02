package com.semple.manager.data.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * @ClassName QueryTaskListReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 16:51
 * @Version 1.0
 */
@Data
public class QueryTaskListReqVo {


    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    // 每页条数
    @NotEmpty(message = "代理商类型不能为空")
    private String agentType;

    @NotEmpty(message = "账户类型不能为空")
    private String acctType;
}

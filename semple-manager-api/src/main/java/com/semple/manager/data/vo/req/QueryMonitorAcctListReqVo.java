package com.semple.manager.data.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @ClassName QueryAcctListReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/5 10:52
 * @Version 1.0
 */
@Data
public class QueryMonitorAcctListReqVo {

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    // 每页条数
    @NotEmpty(message = "代理商类型不能为空")
    private String agentType;


    private String platform;

    private String accts;

    private List<String> acctList;
}

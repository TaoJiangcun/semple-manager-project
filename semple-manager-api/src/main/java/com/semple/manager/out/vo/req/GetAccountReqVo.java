package com.semple.manager.out.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @ClassName GetAccountReqVo
 * @Description 获取广告计划广告账户列表请求vo
 * @Author aofaming
 * @Date 2024/4/1 13:58
 * @Version 1.0
 */
@Data
public class GetAccountReqVo implements Serializable {


    @NotNull(message = "第几页不可为空")
    private Long pageNum;

    @NotNull(message = "页面条数不可为空")
    private Long pageSize;

    private String advertiserId;

    @NotNull(message = "代理商类型不可为空")
    private String agentType;

    @NotNull(message = "账户类型不可为空")
    private String acctType;
}

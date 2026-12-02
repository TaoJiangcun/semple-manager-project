package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryBatchAdvAcctReqVo
 * @Description 批量编辑查询广告账户接口参数
 * @Author aofaming
 * @Date 2024/7/2 15:42
 * @Version 1.0
 */
@Data
public class QueryBatchAdvAcctReqVo implements Serializable {

    /**
     * 模糊参数：账号id、账号名称
     */
    private String filterParam;

    /**
     * 所属客户
     */
    private String custId;


    private Long agentId;

    private Long acctTypeId;
    private Long systemTagId;
    private String advertiserSubject;

    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

}

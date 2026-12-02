package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/7/22 10:12
 * @description: 二代订单分页
 */
@Data
public class TransRecordSecondaryPageReqVo extends PageReqVo {

    /**
     * 代理商ID
     */
    private Long agentId;

    /**
     * 客户ID
     */
    private String custId;

    /**
     * 平台ID
     */
    private String platformId;

    /**
     * id
     */
    private Long id;

    /**
     * 公司ID
     */
    @JsonIgnore
    private Long corporateId;
}

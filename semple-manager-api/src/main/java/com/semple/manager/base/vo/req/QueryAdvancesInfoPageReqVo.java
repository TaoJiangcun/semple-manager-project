package com.semple.manager.base.vo.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zengzhewen
 * @date 2025/4/21 14:06
 * @description: 垫款明细分页查询入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class QueryAdvancesInfoPageReqVo extends PageReqVo{

    private Integer advancesStatus;

    private String custId;

    // 客户标签
    private Integer custTag;

    private Long corporateId;
}

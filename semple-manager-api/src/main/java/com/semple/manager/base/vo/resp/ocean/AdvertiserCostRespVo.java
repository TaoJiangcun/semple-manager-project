package com.semple.manager.base.vo.resp.ocean;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/1/16 15:11
 * @description:
 */
@Data
public class AdvertiserCostRespVo {

    /**
     * 广告账户
     */
    private String advertiserId;

    /**
     * 金额
     */
    private BigDecimal amount;
}

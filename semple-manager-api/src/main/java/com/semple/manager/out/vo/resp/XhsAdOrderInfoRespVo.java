package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年09月09日 15:26
 * @description
 */
@Data
public class XhsAdOrderInfoRespVo {
    // 计划id
    private Long campaignId;
    // 计划名称
    private String campaignName;
    // 投放时间
    private String launchDate;
    // 消耗金额
    private Long orderAmount;
}

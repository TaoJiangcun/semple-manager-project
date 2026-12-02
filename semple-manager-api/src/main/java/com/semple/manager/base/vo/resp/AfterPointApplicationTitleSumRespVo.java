package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月26日 17:28
 * @classname AfterPointApplicationTitleSumRespVo
 * @description 后返申请列表页数据统计
 */
@Data
public class AfterPointApplicationTitleSumRespVo {
    /**
     * 待后返金额
     */
    private BigDecimal pendingRebateAmount;

    /**
     * 已后返金额
     */
    private BigDecimal rebatedAmount;
}

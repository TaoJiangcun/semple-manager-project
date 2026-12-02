package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.OceanConsumeHistory;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年08月20日 17:29
 * @description
 */
public interface OceanConsumeHistoryService extends IService<OceanConsumeHistory> {
    Boolean syncYesterdayData(String tableName,String dayStr);

    BigDecimal getYesterdayConsumeCount(Long advertiserId, Long agentId);

    BigDecimal get30DaysConsumeCount(Long advertiserId,Long agentId);
}

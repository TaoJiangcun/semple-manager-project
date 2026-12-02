package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.OceanConsumeHistory;
import com.semple.manager.base.mapper.ocean.OceanConsumeHistoryMapper;
import com.semple.manager.base.service.ocean.OceanConsumeHistoryService;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

/**
 * @author feilong
 * @date 2025年08月20日 17:29
 * @description
 */
@Service
public class OceanConsumeHistoryServiceImpl extends ServiceImpl<OceanConsumeHistoryMapper, OceanConsumeHistory> implements OceanConsumeHistoryService {
    @Override
    public Boolean syncYesterdayData(String tableName,String dayStr) {
        return baseMapper.syncData(tableName, dayStr);
    }

    @Override
    public BigDecimal getYesterdayConsumeCount(Long advertiserId,Long agentId) {
        return baseMapper.getYesterdayConsumeCount(advertiserId, agentId);
    }

    @Override
    public BigDecimal get30DaysConsumeCount(Long advertiserId,Long agentId) {
        return baseMapper.get30DaysConsumeCount(advertiserId, agentId);
    }
}

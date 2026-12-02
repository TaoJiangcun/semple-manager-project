package com.semple.manager.report.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.vo.resp.ocean.AdvertiserCostRespVo;
import com.semple.manager.report.bean.ocean.TransRecordOceanSecondary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/8/12 09:39
 * @description: 巨量二代订单 mapper
 */
@Mapper
public interface TransRecordOceanSecondaryMapper extends BaseMapper<TransRecordOceanSecondary> {

    /**
     * 查询指定代理商+日期下的，广告账户总充值金额
     * @param advertiserIds
     * @param agentIds
     * @param start
     * @param end
     * @return
     */
    List<AdvertiserCostRespVo> queryAdvertiserPayAmount(@Param("advertiserIds") List<String> advertiserIds, @Param("agentIds") List<Long> agentIds, @Param("start") Date start, @Param("end") Date end);
}

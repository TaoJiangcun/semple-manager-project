package com.semple.manager.report.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.vo.resp.ocean.AdvertiserCostRespVo;
import com.semple.manager.report.bean.ocean.TransRecord;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * 交易记录 Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-09-18
 */
@Repository
public interface TransRecordMapper extends BaseMapper<TransRecord> {

    /**
     * 查询指定代理商+日期下的，广告账户总充值金额
     * @param advertiserIds
     * @param agentIds
     * @param start
     * @param end
     * @return
     */
    List<AdvertiserCostRespVo> queryAdvertiserPayAmount(@Param("advertiserIds") List<Long> advertiserIds, @Param("agentIds") List<Long> agentIds, @Param("start") Date start, @Param("end") Date end);
}

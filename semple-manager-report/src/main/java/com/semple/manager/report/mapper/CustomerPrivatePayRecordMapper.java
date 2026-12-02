package com.semple.manager.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.vo.req.PayRecordStatisticsReqVo;
import com.semple.manager.report.bean.CustomerPrivatePayRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 *  Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-09-25
 */
@Mapper
public interface CustomerPrivatePayRecordMapper extends BaseMapper<CustomerPrivatePayRecord> {

    /**
     * 首页数据概率-打款统计-对私
     * @param param
     * @return
     */
    BigDecimal statisticsAmount(@Param("param") PayRecordStatisticsReqVo param, @Param("startTime") String startTime, @Param("endTime") String endTime);
}

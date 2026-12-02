package com.semple.manager.report.service;

import com.semple.manager.base.vo.req.DataOverviewReqVo;
import com.semple.manager.base.vo.req.PayRecordStatisticsReqVo;
import com.semple.manager.base.vo.resp.DataOverviewRespVo;
import com.semple.manager.base.vo.resp.SubjectCostRankRespVo;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/9/24 11:06
 * @description: 数据概览
 */
public interface DataOverviewService {

    /**
     * 数据概览
     */
    List<DataOverviewRespVo> dataOverview(DataOverviewReqVo param);

    /**
     * 打款统计
     * @param param
     * @return
     */
    List<DataOverviewRespVo> payRecordStatistics(PayRecordStatisticsReqVo param);

    /**
     * 主体消耗top20/账户消耗top20
     * @param param
     * @param type 1:主体消耗top20  2:账户消耗top20
     * @return
     */
    List<SubjectCostRankRespVo> subjectCostRank(DataOverviewReqVo param, Integer type);

    /**
     * 根据日期范围，获取要查询的表名
     *
     * @param startDay
     * @param endDay
     * @return
     */
    List<String> getTableNames(String startDay, String endDay);

}

package com.semple.manager.report.service.xhs;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.vo.resp.xhs.XhsConsumeReportSyncStatusRespVo;
import com.semple.manager.report.bean.xhs.XhsConsumeReport;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface XhsConsumeReportService extends IService<XhsConsumeReport> {
    void syncData(String dayStr);

    String initializeTable(String dayStr);

    /**
     * 近期轮巡同步小红书消耗报表。
     *
     * @return 实际触发同步的日期列表
     */
    List<String> syncRecentData();

    void updateData(String startDate, String endDate);

    XhsConsumeReportSyncStatusRespVo syncStatus();

    /**
     * 判断当前是否可以执行小红书消耗同步任务。
     *
     * @return true 表示没有任务处理中，false 表示已有任务处理中
     */
    Boolean checkSyncTaskAvailable();

    void checkTableExists(String tableName);

    void checkSyncTask();

    /**
     * 广告账户消耗
     * @param advertiserIds
     * @param corporateId
     * @param start
     * @param end
     * @return
     */
    Map<String, BigDecimal> queryAdvertiserCostAmount(List<String> advertiserIds, Long corporateId, String start, String end);
}

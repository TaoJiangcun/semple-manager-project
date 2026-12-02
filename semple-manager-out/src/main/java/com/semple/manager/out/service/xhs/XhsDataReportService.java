package com.semple.manager.out.service.xhs;

import com.semple.manager.out.vo.resp.XhsReportOfflineAccountPageRespVo;

/**
   * @author feilong
   * @date 2025/9/2 13:40
   * @description 小红书数据报表服务
   */
public interface XhsDataReportService {

  /**
    * @author feilong
    * @date 2025/9/2 14:29
   * @param advertiserId 广告主ID
   * @param startDate 开始时间
   * @param endDate 结束时间
   * @param timeUnit 时间维度"DAY"：分天 "HOUR"：分时 "SUMMARY"：汇总,默认分天
   * @return null
    * @description 账户层级离线报表数据
    */
  XhsReportOfflineAccountPageRespVo getReportOfflineAccount(String token, Long advertiserId, String startDate, String endDate, String timeUnit, Integer pageNum, Integer pageSize);

}

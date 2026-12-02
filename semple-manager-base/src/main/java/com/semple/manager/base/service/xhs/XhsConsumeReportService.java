package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsConsumeReport;
import com.semple.manager.base.vo.req.xhs.XhsConsumeReportReqVo;
import com.semple.manager.base.vo.resp.XhsConsumeReportStatisticsRespVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface XhsConsumeReportService extends IService<XhsConsumeReport> {

    Page<XhsConsumeReportStatisticsRespVo> queryPage(XhsConsumeReportReqVo reqVo);

    /**
     * 详情分页
     * @param reqVo
     * @return
     */
    Page<XhsConsumeReportStatisticsRespVo> detailList(XhsConsumeReportReqVo reqVo);

    XhsConsumeReportStatisticsRespVo amountStatistics(XhsConsumeReportReqVo reqVo);

    /**
     * 广告主金额统计
     * @param brandUserIds
     * @param startDay
     * @param endDay
     * @return
     */
    List<XhsConsumeReport> getSumFee(List<String> brandUserIds, String startDay, String endDay);
}

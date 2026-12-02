package com.semple.manager.feign.report.hystrix;

import com.semple.manager.base.vo.req.xhs.XhsReportDarkSpotDataReqVo;
import com.semple.manager.feign.report.XhsReportDarkSpotAssessmentFeignService;
import com.semple.manager.report.vo.XhsReportDarkSpotAssessmentRespVo;
import com.semple.manager.utils.util.Result;

/**
 * @author zengzhewen
 * @date 2025/9/16 14:08
 * @description: 熔断器
 */
public class XhsReportDarkSpotAssessmentHystrix implements XhsReportDarkSpotAssessmentFeignService {

    @Override
    public Result<Boolean> calculateData(String date) {
        return Result.error();
    }


    @Override
    public Result<XhsReportDarkSpotAssessmentRespVo> getData(String sortField, Integer sortType) {
        return Result.error();
    }
}

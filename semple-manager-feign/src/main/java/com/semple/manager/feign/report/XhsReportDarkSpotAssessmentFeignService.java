package com.semple.manager.feign.report;

import com.semple.manager.feign.report.hystrix.XhsReportDarkSpotAssessmentHystrix;
import com.semple.manager.report.vo.XhsReportDarkSpotAssessmentRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zengzhewen
 * @date 2025/9/16 14:05
 * @description: 暗点考核
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsReportDarkSpotAssessmentFeignService", fallback = XhsReportDarkSpotAssessmentHystrix.class, path = "/api")
public interface XhsReportDarkSpotAssessmentFeignService {

    /**
     * 暗点考核计算
     * @param date
     * @return
     */
    @GetMapping("/report/xhs/darkSpot/calculateData")
    Result<Boolean> calculateData(@RequestParam("date") String date);

    /**
     * 获取最新数据列表
     * @return
     */
    @GetMapping("/report/xhs/darkSpot/getData")
    Result<XhsReportDarkSpotAssessmentRespVo> getData(@RequestParam("sortField") String sortField, @RequestParam("sortType") Integer sortType);
}

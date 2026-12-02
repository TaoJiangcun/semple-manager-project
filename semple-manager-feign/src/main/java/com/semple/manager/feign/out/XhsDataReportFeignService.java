package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.XhsDataReportHystrix;
import com.semple.manager.out.vo.resp.XhsReportOfflineAccountPageRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author feilong
 * @date 2025年09月03日 10:57
 * @description
 */
@FeignClient(value = "semple-manager-gateway", contextId = "xhsDataReportFeignService",fallback = XhsDataReportHystrix.class,path = "/api")
public interface XhsDataReportFeignService {
    @GetMapping("/out/xhs/dataReport/getReportOfflineAccount")
    Result<XhsReportOfflineAccountPageRespVo> getReportOfflineAccount(
            @RequestParam("token") String token,
            @RequestParam("advertiserId") Long advertiserId,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam(value = "timeUnit",required = false) String timeUnit,
            @RequestParam(value = "pageNum", defaultValue = "1")Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "500") Integer pageSize);
}

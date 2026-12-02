package com.semple.manager.feign.report;

import com.semple.manager.base.vo.req.xhs.XhsConsumeReportUpdateReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsConsumeReportSyncStatusRespVo;
import com.semple.manager.feign.report.hystrix.XhsConsumeReportHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsConsumeReportFeginService", fallback = XhsConsumeReportHystrix.class,path = "/api")
public interface XhsConsumeReportFeginService {
    @GetMapping("/report/xhs/consumeReport/syncData")
    Result<String> syncData(@RequestParam(value = "dayStr", required = false)String dayStr);
    @GetMapping("/report/xhs/consumeReport/syncRecentData")
    Result<List<String>> syncRecentData();
    @GetMapping("/report/xhs/consumeReport/checkSyncTask")
    Result<String> checkSyncTask();
    @GetMapping("/report/xhs/consumeReport/checkSyncTaskAvailable")
    Result<Boolean> checkSyncTaskAvailable();
    @PostMapping("/report/xhs/consumeReport/updateData")
    Result<String> updateData(@RequestBody XhsConsumeReportUpdateReqVo reqVo);
    @GetMapping("/report/xhs/consumeReport/syncStatus")
    Result<XhsConsumeReportSyncStatusRespVo> syncStatus();
}

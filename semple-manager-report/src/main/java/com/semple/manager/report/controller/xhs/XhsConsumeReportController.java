package com.semple.manager.report.controller.xhs;

import com.semple.manager.base.vo.req.xhs.XhsConsumeReportUpdateReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsConsumeReportSyncStatusRespVo;
import com.semple.manager.report.annotation.PreAuthorize;
import com.semple.manager.report.service.xhs.XhsConsumeReportService;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author feilong
 * @date 2025年09月16日 13:53
 * @description
 */
@Slf4j
@RestController
@RequestMapping("/xhs/consumeReport")
public class XhsConsumeReportController {
    @Autowired
    private XhsConsumeReportService xhsConsumeReportService;
    @GetMapping("/syncData")
    public Result<String> syncData(@RequestParam(value = "dayStr", required = false)String dayStr) {
        xhsConsumeReportService.syncData(dayStr);
        return Result.success();
    }

    /**
     * 近期轮巡同步小红书消耗报表。
     *
     * @return 实际触发同步的日期列表
     */
    @GetMapping("/syncRecentData")
    public Result<List<String>> syncRecentData() {
        return Result.success(xhsConsumeReportService.syncRecentData());
    }

    @GetMapping("/checkSyncTask")
    public Result<String> checkSyncTask() {
        xhsConsumeReportService.checkSyncTask();
        return Result.success();
    }

    /**
     * 判断当前是否可以执行小红书消耗同步任务。
     *
     * @return true 表示没有任务处理中，false 表示已有任务处理中
     */
    @GetMapping("/checkSyncTaskAvailable")
    public Result<Boolean> checkSyncTaskAvailable() {
        return Result.success(xhsConsumeReportService.checkSyncTaskAvailable());
    }

    @PostMapping("/updateData")
    @PreAuthorize(prems = "xhsReport:updateData")
    public Result<String> updateData(@Valid @RequestBody XhsConsumeReportUpdateReqVo reqVo) {
        this.startUpdateDataTask(reqVo);
        return Result.success();
    }

    /**
     * 异步执行小红书消耗手动更新任务，避免页面请求等待长时间同步任务。
     *
     * @param reqVo 手动更新请求参数
     */
    private void startUpdateDataTask(XhsConsumeReportUpdateReqVo reqVo) {
        CompletableFuture.runAsync(() -> {
            try {
                xhsConsumeReportService.updateData(reqVo.getStartDate(), reqVo.getEndDate());
            } catch (Exception e) {
                log.error("手动更新小红书消耗报表数据异常，startDate={}, endDate={}", reqVo.getStartDate(), reqVo.getEndDate(), e);
            }
        });
    }

    @GetMapping("/syncStatus")
    public Result<XhsConsumeReportSyncStatusRespVo> syncStatus() {
        return Result.success(xhsConsumeReportService.syncStatus());
    }
}

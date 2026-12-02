package com.semple.manager.feign.report.hystrix;

import com.semple.manager.base.vo.req.xhs.XhsConsumeReportUpdateReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsConsumeReportSyncStatusRespVo;
import com.semple.manager.feign.report.XhsConsumeReportFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author feilong
 * @date 2025年09月08日 17:24
 * @description
 */
@Component
public class XhsConsumeReportHystrix implements XhsConsumeReportFeginService {
    @Override
    public Result<String> syncData(String dayStr) {
        return Result.error();
    }

    @Override
    public Result<List<String>> syncRecentData() {
        return Result.error();
    }

    @Override
    public Result<String> checkSyncTask() {
        return Result.error();
    }

    @Override
    public Result<Boolean> checkSyncTaskAvailable() {
        return Result.error();
    }

    @Override
    public Result<String> updateData(XhsConsumeReportUpdateReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<XhsConsumeReportSyncStatusRespVo> syncStatus() {
        return Result.error();
    }
}

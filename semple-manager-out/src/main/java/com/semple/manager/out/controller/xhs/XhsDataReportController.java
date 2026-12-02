package com.semple.manager.out.controller.xhs;

import com.semple.manager.out.service.xhs.XhsDataReportService;
import com.semple.manager.out.vo.resp.XhsReportOfflineAccountPageRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author feilong
 * @date 2025年09月03日 10:49
 * @description
 */
@RestController
@RequestMapping("/xhs/dataReport")
public class XhsDataReportController {
    @Autowired
    private XhsDataReportService xhsDataReportService;

    @GetMapping("/getReportOfflineAccount")
    public Result<XhsReportOfflineAccountPageRespVo> getReportOfflineAccount(
            @RequestParam("token") String token,
            @RequestParam("advertiserId") Long advertiserId,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam(value = "timeUnit",required = false) String timeUnit,
            @RequestParam(value = "pageNum", defaultValue = "1")Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "500") Integer pageSize) {
        return Result.success(xhsDataReportService.getReportOfflineAccount(token, advertiserId, startDate, endDate,timeUnit, pageNum, pageSize));
    }
}

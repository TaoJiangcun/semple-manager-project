package com.semple.manager.out.controller.xhs;

import com.semple.manager.base.vo.req.xhs.XhsTransactionRecordReqVo;
import com.semple.manager.out.service.xhs.XhsAccountService;
import com.semple.manager.out.vo.resp.XhsAdOrderInfoRespVo;
import com.semple.manager.out.vo.resp.XhsSubAccountPageRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年09月03日 13:43
 * @description
 */
@RestController
@RequestMapping("/xhs/account")
public class XhsAccountController {
    @Autowired
    private XhsAccountService xhsAccountService;

    @GetMapping("/queryXhsSubAccount")
    public Result<XhsSubAccountPageRespVo> queryXhsSubAccount(
            @RequestParam("token") String token,
            @RequestParam("userId") String userId,
            @RequestParam("page") Integer page,
            @RequestParam("pageSize") Integer pageSize,
            @RequestParam(value = "virtualSellerId", required = false) String virtualSellerId,
            @RequestParam(value = "createTimeStart", required = false) Long createTimeStart,
            @RequestParam(value = "createTimeEnd", required = false) Long createTimeEnd) {
        return Result.success(xhsAccountService.queryXhsSubAccount(token,userId, page, pageSize,virtualSellerId, createTimeStart, createTimeEnd));
    }

    @GetMapping("/queryXhsAdOrderInfo")
    public Result<List<XhsAdOrderInfoRespVo>> queryXhsAdOrderInfo(
            @RequestParam("token") String token,
            @RequestParam("advertiserId") Long advertiserId,
            @RequestParam("startTime") String startTime,
            @RequestParam("endTime") String endTime,
            @RequestParam("page") Integer page,
            @RequestParam("pageSize") Integer pageSize) {
        return Result.success(xhsAccountService.queryXhsAdOrderInfo(token,advertiserId, startTime, endTime, page, pageSize));
    }

    /**
     * 批量查询小红书子账号指定日期的资金流水消耗。
     *
     * @param reqVo 批量查询请求体
     * @return 子账号ID与消耗金额的映射
     */
    @PostMapping("/queryTransactionRecord")
    public Result<Map<String, BigDecimal>> queryTransactionRecord(@RequestBody XhsTransactionRecordReqVo reqVo){
        return Result.success(xhsAccountService.queryTransactionRecord(reqVo.getToken(), reqVo.getUserId(), reqVo.getVirtualSellerIds(), reqVo.getStartTime(), reqVo.getEndTime(), reqVo.getPage(), reqVo.getPageSize(), reqVo.getDateKey(), reqVo.getWalletTypeList(), reqVo.getTradeTypeList()));
    }

}

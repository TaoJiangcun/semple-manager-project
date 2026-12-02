package com.semple.manager.feign.out;

import com.semple.manager.base.vo.req.xhs.XhsTransactionRecordReqVo;
import com.semple.manager.feign.out.hystrix.XhsAccountHystrix;
import com.semple.manager.out.vo.resp.XhsAdOrderInfoRespVo;
import com.semple.manager.out.vo.resp.XhsSubAccountPageRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@FeignClient(value = "semple-manager-gateway", contextId = "xhsAccountFeignService",fallback = XhsAccountHystrix.class,path = "/api")
public interface XhsAccountFeignService {
    @GetMapping("/out/xhs/account/queryXhsSubAccount")
    Result<XhsSubAccountPageRespVo> queryXhsSubAccount(
            @RequestParam("token") String token,
            @RequestParam("userId") String userId,
            @RequestParam("page") Integer page,
            @RequestParam("pageSize") Integer pageSize,
            @RequestParam(value = "virtualSellerId", required = false) String virtualSellerId,
            @RequestParam(value = "createTimeStart", required = false) Long createTimeStart,
            @RequestParam(value = "createTimeEnd", required = false) Long createTimeEnd);
    @GetMapping("/out/xhs/account/queryXhsAdOrderInfo")
    Result<List<XhsAdOrderInfoRespVo>> queryXhsAdOrderInfo(
            @RequestParam("token") String token,
            @RequestParam("advertiserId") Long advertiserId,
            @RequestParam("startTime") String startTime,
            @RequestParam("endTime") String endTime,
            @RequestParam("page") Integer page,
            @RequestParam("pageSize") Integer pageSize);

    /**
     * 批量查询小红书子账号指定日期的资金流水消耗。
     *
     * @param reqVo 批量查询请求体
     * @return 子账号ID与消耗金额的映射
     */
    @PostMapping("/out/xhs/account/queryTransactionRecord")
    Result<Map<String, BigDecimal>> queryTransactionRecord(@RequestBody XhsTransactionRecordReqVo reqVo);
}

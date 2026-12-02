package com.semple.manager.feign.out.hystrix;

import com.semple.manager.base.vo.req.xhs.XhsTransactionRecordReqVo;
import com.semple.manager.feign.out.XhsAccountFeignService;
import com.semple.manager.out.vo.resp.XhsAdOrderInfoRespVo;
import com.semple.manager.out.vo.resp.XhsSubAccountPageRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年09月03日 13:55
 * @description
 */
@Component
public class XhsAccountHystrix implements XhsAccountFeignService {
    @Override
    public Result<XhsSubAccountPageRespVo> queryXhsSubAccount(String token, String userId, Integer page, Integer pageSize, String virtualSellerId, Long createTimeStart, Long createTimeEnd) {
        return Result.error();
    }

    @Override
    public Result<List<XhsAdOrderInfoRespVo>> queryXhsAdOrderInfo(String token, Long advertiserId, String startTime, String endTime, Integer page, Integer pageSize) {
        return Result.error();
    }

    @Override
    public Result<Map<String, BigDecimal>> queryTransactionRecord(XhsTransactionRecordReqVo reqVo) {
        return Result.error();
    }
}

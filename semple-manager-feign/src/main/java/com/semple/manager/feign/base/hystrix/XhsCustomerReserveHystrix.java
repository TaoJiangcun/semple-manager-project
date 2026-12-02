package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.resp.GetCustReserveAcctRespVo;
import com.semple.manager.base.vo.resp.GetReserveAcctRespVo;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.feign.base.XhsCustomerReserveFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/5/12 09:53
 * @description: 小红书备款账户feign 熔断器
 */
@Component
public class XhsCustomerReserveHystrix implements XhsCustomerReserveFeignService {

    @Override
    public Result<List<GetCustReserveAcctRespVo>> getCustReserveAcct(String custId) {
        return Result.error();
    }

    @Override
    public Result<GetReserveAmoutRespVo> getReserveAmount(String id) {
        return Result.error();
    }

    @Override
    public Result<GetReserveAcctRespVo> getReserveAcct(String reserveId) {
        return Result.error();
    }

    @Override
    public Result<GetReserveAcctRespVo> getReserveAcctByRechargeId(Long advertiserId) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateIncrFrozenAmount(String id, BigDecimal amount) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateReduceFrozenAmount(String id, BigDecimal amount) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateIncrTotalAmount(String id, BigDecimal amount) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateReduceTotalAmount(String id, BigDecimal amount) {
        return Result.error();
    }

    @Override
    public Result<List<String>> queryEffectiveIds(List<String> ids) {
        return Result.error();
    }

    @Override
    public Result<BigDecimal> incrTotalAmount(String id, BigDecimal amount, String transNo, String tranType) {
        return Result.error();
    }
}

package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.resp.GetCustReserveAcctRespVo;
import com.semple.manager.base.vo.resp.GetReserveAcctRespVo;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName CustomerReserveHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/23 14:10
 * @Version 1.0
 */
@Component
public class CustomerReserveHystrix implements CustomerReserveFeignService {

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
    public Result<GetReserveAcctRespVo> getReserveAcctByRechargeId(Long advertiserId, Long agentId) {
        return Result.error();
    }

    @Override
    public Result<GetReserveAcctRespVo> getSecondReserveAcctByRechargeId(Long advertiserId, Long agentId) {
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
    public Result<BigDecimal> incrTotalAmount(String id, BigDecimal amount, String transNo, String tranType) {
        return Result.error();
    }

    @Override
    public Result<List<String>> queryEffectiveIds(List<String> ids) {
        return Result.error();
    }
}

package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.TencentApiFeignService;
import com.semple.manager.out.vo.req.TxGetIllegalComplaintReqVo;
import com.semple.manager.out.vo.req.TxGetPunishmentReqVo;
import com.semple.manager.out.vo.resp.*;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月04日 10:36
 * @description
 */
@Component
public class TencentApiHystrix implements TencentApiFeignService {
    @Override
    public Result<TxGetAdvApiRespVo> getAdvertiser(String accessToken, Long cursor) {
        return Result.error();
    }

    @Override
    public Result<TxGetWalletInfo> getWalletInfo(String accessToken, Long accountId) {
        return Result.error();
    }

    @Override
    public Result<List<TxGetWalletBindingAdvertiser>> getWalletBindingAdvertiser(String accessToken, Long agencyId, Long walletId) {
        return Result.error();
    }

    @Override
    public Result<TxGetPunishmentPageRespVo> getPunishment(TxGetPunishmentReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<TxGetIllegalComplaintPageRespVo> getIllegalComplaint(TxGetIllegalComplaintReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<Boolean> refreshToken() {
        return Result.error();
    }
}

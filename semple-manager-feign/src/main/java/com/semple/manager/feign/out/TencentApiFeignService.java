package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.TencentApiHystrix;
import com.semple.manager.out.vo.req.TxGetIllegalComplaintReqVo;
import com.semple.manager.out.vo.req.TxGetPunishmentReqVo;
import com.semple.manager.out.vo.resp.*;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "tencentApiFeignService",fallback = TencentApiHystrix.class,path = "/api")
public interface TencentApiFeignService {
    @GetMapping("/out/tx/api/getAdvertiser")
    Result<TxGetAdvApiRespVo> getAdvertiser(@RequestParam("accessToken") String accessToken, @RequestParam("cursor") Long cursor);


    @GetMapping("/out/tx/api/getWalletInfo")
    Result<TxGetWalletInfo> getWalletInfo(@RequestParam("accessToken") String accessToken, @RequestParam("accountId") Long accountId);

    @GetMapping("/out/tx/api/getWalletBindingAdvertiser")
    Result<List<TxGetWalletBindingAdvertiser>> getWalletBindingAdvertiser(@RequestParam("accessToken") String accessToken, @RequestParam("agencyId") Long agencyId, @RequestParam("walletId") Long walletId);

    @PostMapping("/out/tx/api/getPunishment")
    Result<TxGetPunishmentPageRespVo> getPunishment(@RequestBody TxGetPunishmentReqVo reqVo);

    @PostMapping("/out/tx/api/getIllegalComplaint")
    Result<TxGetIllegalComplaintPageRespVo> getIllegalComplaint(@RequestBody TxGetIllegalComplaintReqVo reqVo);

    @GetMapping("/out/tx/api/refreshToken")
    Result<Boolean> refreshToken();
    }

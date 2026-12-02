package com.semple.manager.out.controller.tx;

import com.semple.manager.common.service.TencentApiService;
import com.semple.manager.out.vo.req.TxGetIllegalComplaintReqVo;
import com.semple.manager.out.vo.req.TxGetPunishmentReqVo;
import com.semple.manager.out.vo.resp.*;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月04日 10:29
 * @description
 */
@RestController
@RequestMapping("/tx/api")
public class TencentApiController {
    @Autowired
    private TencentApiService tencentApiService;

    @GetMapping("/getAdvertiser")
    public Result<TxGetAdvApiRespVo> getAdvertiser(String accessToken, Long cursor){
        return Result.success(tencentApiService.getAdvertiser(accessToken, cursor));
    }

    @GetMapping("/getWalletInfo")
    public Result<TxGetWalletInfo> getWalletInfo(String accessToken, Long accountId){
        return Result.success(tencentApiService.getWalletInfo(accessToken, accountId));
    }

    @GetMapping("/getWalletBindingAdvertiser")
    public Result<List<TxGetWalletBindingAdvertiser>> getWalletBindingAdvertiser(String accessToken, Long agencyId, Long walletId){
        return Result.success(tencentApiService.getWalletBindingAdvertiser(accessToken, agencyId, walletId));
    }
    @PostMapping("/getPunishment")
    public Result<TxGetPunishmentPageRespVo> getPunishment(@RequestBody TxGetPunishmentReqVo reqVo){
        return Result.success(tencentApiService.getPunishment(reqVo));
    }
    @PostMapping("/getIllegalComplaint")
    public Result<TxGetIllegalComplaintPageRespVo> getIllegalComplaint(@RequestBody TxGetIllegalComplaintReqVo reqVo){
        return Result.success(tencentApiService.getIllegalComplaint(reqVo));
    }

    /**
     * @Param state
     * @Param authorizationCode
     * @Return com.semple.manager.utils.util.Result<com.semple.manager.utils.util.Result>
     * @Author feilong
     * @Date 2026/4/10 15:34
     * @Description 腾讯获取token授权回调
     */
    @GetMapping("/authCallback")
    public Result<Result> getAccessToken(@RequestParam String state, @RequestParam String authorizationCode){
        return Result.success(tencentApiService.getAccessToken(state,authorizationCode));
    }

    /**
     * @Param refreshToken
    * @Param agentId
    * @Param authUser
     * @Return com.semple.manager.utils.util.Result<java.lang.Boolean>
     * @Author feilong
     * @Date 2026/4/10 15:35
     * @Description 腾讯刷新token接口
     */
    @GetMapping("/refreshToken")
    public Result<Boolean> refreshToken(){
        return Result.success(tencentApiService.refreshToken());
    }
}

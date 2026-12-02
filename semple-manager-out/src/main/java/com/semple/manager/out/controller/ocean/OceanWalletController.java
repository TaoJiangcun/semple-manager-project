package com.semple.manager.out.controller.ocean;

import com.semple.manager.common.service.OceanWalletService;
import com.semple.manager.data.vo.req.QueryWalletInfoListReqVo;
import com.semple.manager.out.vo.resp.OceanWalletAccountRelationRespVo;
import com.semple.manager.out.vo.resp.OceanWalletIdListRespVo;
import com.semple.manager.out.vo.resp.OceanWalletInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月04日 14:55
 * @description
 */
@RestController
@RequestMapping("/ocean/wallet")
public class OceanWalletController {
    @Autowired
    private OceanWalletService oceanWalletService;
    @GetMapping("/getWalletIdList")
    public Result<OceanWalletIdListRespVo> getWalletIdList(@RequestParam String accessToken, @RequestParam String accountId, @RequestParam String accountType) {
        return Result.success(oceanWalletService.getWalletIdList(accessToken, accountId, accountType));
    }

    @PostMapping("/getWalletInfoList")
    public Result<List<OceanWalletInfoRespVo>> getWalletInfoList(@RequestBody QueryWalletInfoListReqVo queryWalletInfoListReqVo) {
        return Result.success(oceanWalletService.getWalletInfoList(queryWalletInfoListReqVo));
    }

    @GetMapping("/getMainWalletInfo")
    public Result<OceanWalletInfoRespVo> getMainWalletInfo(@RequestParam String accessToken, @RequestParam String accountId, @RequestParam String accountType,
                                                           @RequestParam Long mainWalletId) {
        return Result.success(oceanWalletService.getMainWalletInfo(accessToken, accountId, accountType, mainWalletId));
    }

    @GetMapping("/getWalletAccountRelationList")
    public Result<List<OceanWalletAccountRelationRespVo>> getWalletAccountRelationList(@RequestParam String accessToken, @RequestParam String accountId,
                                                                                       @RequestParam String accountType, @RequestParam Long walletId) {
        return Result.success(oceanWalletService.getWalletAccountRelationList(accessToken, accountId, accountType, walletId));
    }

}

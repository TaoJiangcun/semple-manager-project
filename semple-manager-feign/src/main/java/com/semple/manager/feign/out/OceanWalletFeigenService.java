package com.semple.manager.feign.out;

import com.semple.manager.data.vo.req.QueryWalletInfoListReqVo;
import com.semple.manager.feign.out.hystrix.OceanWalletHystrix;
import com.semple.manager.out.vo.resp.OceanWalletAccountRelationRespVo;
import com.semple.manager.out.vo.resp.OceanWalletIdListRespVo;
import com.semple.manager.out.vo.resp.OceanWalletInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "OceanWalletFeigenService",fallback = OceanWalletHystrix.class,path = "/api")
public interface OceanWalletFeigenService {
    @GetMapping("/out/ocean/wallet/getWalletIdList")
    Result<OceanWalletIdListRespVo> getWalletIdList(@RequestParam(value = "accessToken")String accessToken,
                                                    @RequestParam(value = "accountId") String accountId,
                                                    @RequestParam(value = "accountType")String accountType);

    @PostMapping("/out/ocean/wallet/getWalletInfoList")
    Result<List<OceanWalletInfoRespVo>> getWalletInfoList(@RequestBody QueryWalletInfoListReqVo queryWalletInfoListReqVo);

    @GetMapping("/out/ocean/wallet/getWalletAccountRelationList")
    Result<List<OceanWalletAccountRelationRespVo>> getWalletAccountRelationList(@RequestParam(value = "accessToken") String accessToken,@RequestParam(value = "accountId") String accountId,@RequestParam(value = "accountType") String accountType, @RequestParam(value = "walletId") Long walletId);

    @GetMapping("/out/ocean/wallet/getMainWalletInfo")
    Result<OceanWalletInfoRespVo> getMainWalletInfo(@RequestParam(value = "accessToken") String accessToken,
                                                           @RequestParam(value = "accountId") String accountId,
                                                           @RequestParam(value = "accountType") String accountType,
                                                           @RequestParam(value = "mainWalletId") Long mainWalletId);
}

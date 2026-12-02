package com.semple.manager.feign.base;


import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;
import com.semple.manager.feign.base.hystrix.TxWalletRebateInfoHystrix;
import com.semple.manager.feign.base.hystrix.WalletRebateInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(value = "semple-manager-gateway", contextId = "txWalletRebateInfoFeginService", fallback = TxWalletRebateInfoHystrix.class,path = "/api")
public interface TxWalletRebateInfoFeginService {

    @GetMapping("/base/tx/wallet/rebate/updateEffectiveStatusById")
    Result<String> updateEffectiveStatusById(@RequestParam("id") Long id);

    @PostMapping("/base/tx/wallet/rebate/queryRebateInfo")
    Result<Map<String, GetWalletRebateInfoRespVo>> queryRebateInfo(@RequestBody QueryWalletRebateInfoReqVo reqVo);
}

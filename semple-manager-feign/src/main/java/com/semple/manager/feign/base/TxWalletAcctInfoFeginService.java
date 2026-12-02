package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.GetWalletInfosReqVo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.feign.base.hystrix.TxWalletAcctInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(value = "semple-manager-gateway", contextId = "txWalletAcctInfoFeginService", fallback = TxWalletAcctInfoHystrix.class,path = "/api")
public interface TxWalletAcctInfoFeginService {



    @PostMapping("/base/tx/wallet/info/queryByWalletIds")
    Result<Map<String,GetWalletInfoRespVo>> queryByWalletIds(@RequestBody GetWalletInfosReqVo reqVo);
}

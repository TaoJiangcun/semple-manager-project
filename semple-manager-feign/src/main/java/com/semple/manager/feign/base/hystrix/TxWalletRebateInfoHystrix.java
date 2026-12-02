package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;
import com.semple.manager.feign.base.TxWalletRebateInfoFeginService;
import com.semple.manager.feign.base.WalletRebateInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TxWalletRebateInfoHystrix implements TxWalletRebateInfoFeginService {

    @Override
    public Result<String> updateEffectiveStatusById(Long id) {
        return Result.error();
    }

    @Override
    public Result<Map<String, GetWalletRebateInfoRespVo>> queryRebateInfo(QueryWalletRebateInfoReqVo reqVo) {
        return Result.error();
    }
}

package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.GetWalletInfosReqVo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.feign.base.TxWalletAcctInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TxWalletAcctInfoHystrix implements TxWalletAcctInfoFeginService {


    @Override
    public Result<Map<String, GetWalletInfoRespVo>> queryByWalletIds(GetWalletInfosReqVo reqVo) {
        return Result.error();
    }
}

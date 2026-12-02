package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.GetWalletInfosReqVo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.feign.base.WalletAcctInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class WalletAcctInfoHystrix  implements WalletAcctInfoFeginService {


    @Override
    public Result<Map<String, GetWalletInfoRespVo>> queryByWalletIds(GetWalletInfosReqVo reqVo) {
        return Result.error();
    }
}

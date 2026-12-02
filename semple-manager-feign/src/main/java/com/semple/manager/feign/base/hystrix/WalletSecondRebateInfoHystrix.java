package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.WalletSecondRebateInfoFeginService;
import com.semple.manager.utils.util.Result;

/**
 * @author zengzhewen
 * @date 2025/12/15 15:54
 * @description:
 */
public class WalletSecondRebateInfoHystrix implements WalletSecondRebateInfoFeginService {

    @Override
    public Result<String> updateEffectiveStatusById(Long id) {
        return Result.error();
    }
}

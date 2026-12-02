package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.feign.base.TxTransRecordDetailNewSecondaryFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TxTransRecordDetailNewSecondaryHystrix implements TxTransRecordDetailNewSecondaryFeignService {

    @Override
    public Result updateFrozenAmount(List<UpdateTranDetailFrozenAmountReqVo> list) {
        return Result.error();
    }
}

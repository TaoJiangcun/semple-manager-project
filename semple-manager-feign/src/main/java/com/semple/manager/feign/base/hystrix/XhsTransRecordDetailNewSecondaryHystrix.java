package com.semple.manager.feign.base.hystrix;


import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.feign.base.XhsTransRecordDetailNewSecondaryFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class XhsTransRecordDetailNewSecondaryHystrix implements XhsTransRecordDetailNewSecondaryFeignService {

    @Override
    public Result updateFrozenAmount(List<UpdateTranDetailFrozenAmountReqVo> list) {
        return Result.error();
    }
}

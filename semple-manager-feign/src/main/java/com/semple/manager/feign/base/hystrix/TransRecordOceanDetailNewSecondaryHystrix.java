package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.feign.base.TransRecordOceanDetailNewSecondaryFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class TransRecordOceanDetailNewSecondaryHystrix implements TransRecordOceanDetailNewSecondaryFeignService {

    @Override
    public Result batchInsert(List<AddTransRecordDetailReqVo> list) {
        return Result.error();
    }

    @Override
    public Result updateFrozenAmount(List<UpdateTranDetailFrozenAmountReqVo> list) {
        return Result.error();
    }
}

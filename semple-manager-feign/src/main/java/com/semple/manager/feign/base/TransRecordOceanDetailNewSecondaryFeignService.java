package com.semple.manager.feign.base;


import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.feign.base.hystrix.TransRecordOceanDetailNewSecondaryHystrix;
import com.semple.manager.feign.base.hystrix.TransRecordOceanNewSecondaryHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "transRecordOceanDetailNewSecondaryFeignService", fallback = TransRecordOceanDetailNewSecondaryHystrix.class,path = "/api")
public interface TransRecordOceanDetailNewSecondaryFeignService {

    @PostMapping("/base/ocean/newSecondary/transDetail/batchInsert")
    public Result batchInsert(@RequestBody List<AddTransRecordDetailReqVo> list);


    @PostMapping("/base/ocean/newSecondary/transDetail/updateFrozenAmount")
    Result  updateFrozenAmount(@RequestBody List<UpdateTranDetailFrozenAmountReqVo>  list);
}

package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.feign.base.hystrix.TxTransRecordDetailNewSecondaryHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "txTransRecordDetailNewSecondaryFeignService", fallback = TxTransRecordDetailNewSecondaryHystrix.class,path = "/api")
public interface TxTransRecordDetailNewSecondaryFeignService {



    @PostMapping("/base/tx/newSecondary/transDetail/updateFrozenAmount")
    Result updateFrozenAmount(@RequestBody List<UpdateTranDetailFrozenAmountReqVo> list);
}

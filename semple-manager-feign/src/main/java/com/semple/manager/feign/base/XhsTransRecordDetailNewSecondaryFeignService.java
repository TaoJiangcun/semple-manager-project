package com.semple.manager.feign.base;


import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.feign.base.hystrix.XhsTransRecordDetailNewSecondaryHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsTransRecordDetailNewSecondaryFeignService", fallback = XhsTransRecordDetailNewSecondaryHystrix.class,path = "/api")
public interface XhsTransRecordDetailNewSecondaryFeignService {


    @PostMapping("/base/xhs/newSecondary/transDetail/updateFrozenAmount")
    Result updateFrozenAmount(@RequestBody List<UpdateTranDetailFrozenAmountReqVo> list);
}

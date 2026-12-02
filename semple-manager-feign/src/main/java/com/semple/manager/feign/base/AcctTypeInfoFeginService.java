package com.semple.manager.feign.base;


import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.feign.base.hystrix.AccountViolationDetailsHystrix;
import com.semple.manager.feign.base.hystrix.AcctTypeInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(value = "semple-manager-gateway", contextId = "acctTypeInfoFeginService", fallback = AcctTypeInfoHystrix.class,path = "/api")
public interface AcctTypeInfoFeginService {


    @PostMapping("/base/acctType/queryByIds")
    Result<List<AcctTypeInfoRespVo>> queryByIds(@RequestBody List<Long> ids);
}

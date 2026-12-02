package com.semple.manager.feign.base;


import com.semple.manager.base.vo.req.QueryBySubjectNamesReqVo;
import com.semple.manager.base.vo.resp.GetPayAcctRespVo;
import com.semple.manager.feign.base.hystrix.CustomerPayAcctHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(value = "semple-manager-gateway", contextId = "customerPayAcctFeginService", fallback = CustomerPayAcctHystrix.class,path = "/api")
public interface CustomerPayAcctFeginService {




    @PostMapping("/base/customer/payAcct/queryBySubjectNames")
    Result<Map<String, GetPayAcctRespVo>> queryBySubjectNames(@RequestBody QueryBySubjectNamesReqVo reqVo);
}

package com.semple.manager.feign.out;


import com.semple.manager.feign.out.hystrix.OceanTransferHystrix;
import com.semple.manager.out.vo.req.QueryCanTransferReqVo;
import com.semple.manager.out.vo.resp.QueryCanTransferResultRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "oceanTransferFeginService",fallback = OceanTransferHystrix.class,path = "/api")
public interface OceanTransferFeginService {







    @PostMapping("/out/ocean/transfer/queryCanTransferBlance")
    Result<List<QueryCanTransferResultRespVo>> queryCanTransferBlance(@RequestBody QueryCanTransferReqVo queryCanTransferReqVo);
}

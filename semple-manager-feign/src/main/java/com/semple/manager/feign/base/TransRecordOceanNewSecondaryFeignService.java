package com.semple.manager.feign.base;


import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetAdvertiserAcctRebateInfoRespVo;
import com.semple.manager.base.vo.resp.GetRebateSecondInfoRespVo;
import com.semple.manager.feign.base.hystrix.TransRecordOceanNewSecondaryHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;
import java.util.Map;

@FeignClient(value = "semple-manager-gateway", contextId = "transRecordOceanNewSecondaryFeignService", fallback = TransRecordOceanNewSecondaryHystrix.class,path = "/api")
public interface TransRecordOceanNewSecondaryFeignService {



    @PostMapping("/base/ocean/newSecondary/trans/add")
    Result add(@RequestBody List<AddTransRecordReqVo> list);



    @GetMapping("/base/ocean/newSecondary/trans/updateStatus")
    Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
                                 @RequestParam("tranStatus") int tranStatus,
                                 @RequestParam("reason") String reason);


    @GetMapping("/base/ocean/newSecondary/trans/queryAdvRechagreList")
    Result<Map<String,List<GetAdvRechargeRespVo>>> queryAdvRechagreList(@RequestParam("advertiserIds") List<Long> advertiserIds, @RequestParam("agentId") Long agentId);



    @PostMapping("/base/ocean/newSecondary/trans/getTranStatusCount")
    public Result<Map<String,Long>>  getTranStatusCount(@RequestBody List<String> advertiserIds);


    @GetMapping("/base/ocean/newSecondary/trans/getRebateInfoByAgent")
    Result<GetRebateSecondInfoRespVo> getRebateInfoByAgent(@RequestParam("agentId") Long agentId,
                                                                  @RequestParam(value = "effectiveTime",required = false) Date effectiveTime,
                                                                  @RequestParam("systemTagId") Long systemTagId,
                                                                  @RequestParam("acctTypeId") Long acctTypeId,
                                                                  @RequestParam("industryTypeId") Long industryTypeId);


    @GetMapping("/base/ocean/newSecondary/trans/getAcctHistoryRebate")
    Result<GetAdvertiserAcctRebateInfoRespVo> getAcctHistoryRebate(@RequestParam("advertiserId") Long advertiserId,
                                                                   @RequestParam("effectiveTime") Date effectiveTime);
}

package com.semple.manager.feign.base;


import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetXhsRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsRebateSecondInfoRespVo;
import com.semple.manager.feign.base.hystrix.TransRecordHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;
import java.util.Map;

@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsTransRecordNewSecondaryFeignService", fallback = TransRecordHystrix.class,path = "/api")
public interface XhsTransRecordNewSecondaryFeignService {


    @PostMapping("/base/xhs/newSecondary/trans/add")
    Result add(@RequestBody List<AddXhsTransRecordReqVo> list);




    @GetMapping("/base/xhs/newSecondary/trans/updateStatus")
    Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
                                        @RequestParam("tranStatus") int tranStatus,
                                        @RequestParam("reason") String reason);


    @GetMapping("/base/xhs/newSecondary/trans/queryAdvRechagreList.do")
    Result<Map<String,List<GetAdvRechargeRespVo>>> queryAdvRechagreList(@RequestParam("advertiserIds") List<String> advertiserIds,@RequestParam("agentId") Long agentId);

    @PostMapping("/base/xhs/newSecondary/trans/getTranStatusCount")
    Result<Map<String,Long>>  getTranStatusCount(@RequestBody List<String> advertiserIds);


    @GetMapping("/base/xhs/newSecondary/trans/getRebateInfoByAgent")
    Result<GetXhsRebateSecondInfoRespVo> getRebateInfoByAgent(@RequestParam("agentId") Long agentId,
                                                              @RequestParam(value = "effectiveTime", required = false) Date effectiveTime,
                                                              @RequestParam("subAdvertiserId") String subAdvertiserId);


    @GetMapping("/base/xhs/newSecondary/trans/getAcctHistoryRebate")
    Result<GetXhsRebateInfoRespVo> getAcctHistoryRebate(@RequestParam("advertiserId") String advertiserId, @RequestParam("effectiveTime") Date effectiveTime);
}

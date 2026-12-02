package com.semple.manager.feign.base;


import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.tx.GetTxRebateSecondInfoRespVo;
import com.semple.manager.feign.base.hystrix.TxTransRecordNewSecondaryHystix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;
import java.util.Map;

@FeignClient(value = "semple-manager-gateway", contextId = "txTransRecordNewSecondaryFeignService", fallback = TxTransRecordNewSecondaryHystix.class,path = "/api")
public interface TxTransRecordNewSecondaryFeignService {



    @PostMapping("/base/tx/newSecondary/trans/add")
    Result add(@RequestBody List<AddXhsTransRecordReqVo> list);




    @GetMapping("/base/tx/newSecondary/trans/updateStatus")
    public Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
                                        @RequestParam("tranStatus") int tranStatus,
                                        @RequestParam("reason") String reason);


    @GetMapping("/base/tx/newSecondary/trans/queryAdvRechagreList")
    Result<Map<String,List<GetAdvRechargeRespVo>>> queryAdvRechagreList(@RequestParam("advertiserIds") List<Long> advertiserIds,@RequestParam("agentId") Long agentId);

    @PostMapping("/base/tx/newSecondary/trans/getTranStatusCount")
    public Result<Map<String,Long>>  getTranStatusCount(@RequestBody List<String> advertiserIds);

    @GetMapping("/base/tx/newSecondary/trans/getRebateInfoByAgent")
    public Result<GetTxRebateSecondInfoRespVo>  getRebateInfoByAgent(@RequestParam("agentId") Long agentId,
                                                                     @RequestParam(value = "effectiveTime", required = false) Date effectiveTime,
                                                                     @RequestParam("industryClassId") Long industryClassId);


    @GetMapping("/base/tx/newSecondary/trans/getAcctHistoryRebate")
    public Result<GetTxRebateInfoRespVo> getAcctHistoryRebate(@RequestParam("advertiserId") Long advertiserId,
                                                              @RequestParam("effectiveTime") Date effectiveTime);
}

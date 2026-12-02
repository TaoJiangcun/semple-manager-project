package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.UpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusSuccessReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.feign.base.hystrix.TransRecordHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @ClassName TransRecordFeginService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 10:52
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "transRecordFeginService", fallback = TransRecordHystrix.class,path = "/api")
public interface TransRecordFeginService {


    @PostMapping("/base/trans/add")
    Result add(@RequestBody List<AddTransRecordReqVo> list);


    @PostMapping("/base/trans/updateFailStatus")
    Result<Integer> updateFailStatus(@RequestBody UpdateTransRecordFailStatusReqVo reqVo);


    @GetMapping("/base/trans/updateStatus")
    Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
                                 @RequestParam("tranStatus") int tranStatus,
                                 @RequestParam("reason") String reason);


    @PostMapping("/base/trans/updateSuccessStatus")
    Result<UpdateTransSuccessRespVo> updateSuccessStatus(@RequestBody UpdateTransStatusReqVo reqVo);


    @GetMapping("/base/trans/queryAdvRechagreList.do")
    Result<Map<String,List<GetAdvRechargeRespVo>>> queryAdvRechagreList(@RequestParam("advertiserIds") List<Long> advertiserIds, @RequestParam("agentId") Long agentId);



    @GetMapping("/base/trans/getRecordStatus")
    Result<Integer> getRecordStatus(@RequestParam("id") String id);
}

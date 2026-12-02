package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.AddPlatformTransferReqVo;
import com.semple.manager.base.vo.req.UpdatePlatformTransferReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.QeuryRechargeRecordRespVo;
import com.semple.manager.feign.base.hystrix.PlatformTransferHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName PlatformTransferFeginService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/17 10:49
 * @Version 1.0
 */

@FeignClient(value = "semple-manager-gateway", contextId = "platformTransferFeginService",fallback = PlatformTransferHystrix.class,path = "/api")
public interface PlatformTransferFeginService {



    @PostMapping("/base/transfer/platform/add.do")
    Result add(@RequestBody AddPlatformTransferReqVo reqVo);



    @PostMapping("/base/transfer/platform/batchInsert.do")
    Result batchInsert(@RequestBody List<AddPlatformTransferReqVo> list);



    @PostMapping("/base/transfer/platform/batchUpdate.do")
    Result batchUpdate(@RequestBody List<UpdatePlatformTransferReqVo> list);


    @PostMapping("/base/transfer/platform/platformSendData.do")
    Result platformSendData();


    @PostMapping("/base/transfer/platform/queryRecharegeRecord.do")
    Result<QeuryRechargeRecordRespVo> queryRecharegeRecord(@RequestParam("id") String id);


    @PostMapping("/base/transfer/platform/queryAdvRechagreList.do")
    Result<List<GetAdvRechargeRespVo>> queryAdvRechagreList(@RequestParam("advertiserId") String  advertiserId);


    @GetMapping("/base/transfer/platform/queryRechargeTotalAmount.do")
    Result<BigDecimal> queryRechargeTotalAmount(@RequestParam("reserveFund") String reserveFund);
}

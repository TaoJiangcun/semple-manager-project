package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.AddTransferTotalReqVo;
import com.semple.manager.base.vo.req.GetNoTransferOrTransferIngReqVo;
import com.semple.manager.base.vo.req.UpdateTransferTotalStatusReqVo;
import com.semple.manager.base.vo.resp.GetTransferTotalRespVo;
import com.semple.manager.feign.base.hystrix.TransferTotalHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @ClassName TransferTotalFeginService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/17 10:56
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "transferTotalFeginService", fallback = TransferTotalHystrix.class,path = "/api")
public interface TransferTotalFeginService {


    @PostMapping("/base/transfer/total/add.do")
    Result addTransferTotal(@RequestBody AddTransferTotalReqVo reqVo);


    @PostMapping("/base/transfer/total/updateTransferStatu.do")
    Result updateTransferStatu(@RequestBody UpdateTransferTotalStatusReqVo reqVo);


    @PostMapping("/base/transfer/total/getNoTransferOrTransferIng.do")
    Result<List<GetTransferTotalRespVo>> getNoTransferOrTransferIng(@RequestBody GetNoTransferOrTransferIngReqVo reqVo);
}

package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.AddWalletTransRecordReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransStatusReqVo;
import com.semple.manager.base.vo.resp.GetRechargeRespVo;
import com.semple.manager.base.vo.resp.GetWalletRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.feign.base.hystrix.TxWalletTransRecordHystrix;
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
@FeignClient(value = "semple-manager-gateway", contextId = "txWalletTransRecordFeginService", fallback = TxWalletTransRecordHystrix.class,path = "/api")
public interface TxWalletTransRecordFeginService {


    @PostMapping("/base/tx/wallet/trans/add")
    Result add(@RequestBody List<AddWalletTransRecordReqVo> reqVo);


    @PostMapping("/base/tx/wallet/trans/updateFailStatus")
    Result updateFailStatus(@RequestBody UpdateWalletTransRecordFailStatusReqVo reqVo);


    @GetMapping("/base/tx/wallet/trans/updateStatus")
    Result updateStatus(@RequestParam("ids") String[] ids,
                        @RequestParam("tranStatus") int tranStatus,
                        @RequestParam("reason") String reason);



    @PostMapping("/base/tx/wallet/trans/updateSuccessStatus")
    Result<UpdateTransSuccessRespVo> updateSuccessStatus(@RequestBody UpdateWalletTransStatusReqVo reqVo);


    @GetMapping("/base/tx/wallet/trans/queryRechagreList")
    Result<Map<String,List<GetWalletRechargeRespVo>>> queryRechagreList(@RequestParam("walletIds") List<Long>  walletIds);
}

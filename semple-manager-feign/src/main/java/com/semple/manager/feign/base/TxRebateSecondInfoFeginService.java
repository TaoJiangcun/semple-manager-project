package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.QueryRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.feign.base.hystrix.TxRebateSecondInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateInfoFeginService
 * @date 2024/8/21
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "txRebateSecondInfoFeginService",fallback = TxRebateSecondInfoHystrix.class,path = "/api")
public interface TxRebateSecondInfoFeginService {
    @PostMapping("/base/tx/rebateSecondInfo/updateEffectiveStatusById")
    Result<String> updateEffectiveStatusById(@RequestParam("id") Long id);



    @PostMapping("/base/tx/rebateSecondInfo/getRebateInfo")
    Result<Map<String, QueryTxRebateInfoRespVo>> getRebateInfo(@RequestBody List<QueryRebateSecondInfoReqVo> queryRebateSecondInfoReqVos);
}

package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.feign.base.hystrix.RebateInfoFeginServiceHystrix;
import com.semple.manager.feign.base.hystrix.TxRebateInfoHystrix;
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
@FeignClient(value = "semple-manager-gateway", contextId = "txRebateInfoFeginService",fallback = TxRebateInfoHystrix.class,path = "/api")
public interface TxRebateInfoFeginService {
    @PostMapping("/base/tx/rebateInfo/updateEffectiveStatusById")
    Result<String> updateEffectiveStatusById(@RequestParam("id") Long id);



    @PostMapping("/base/tx/rebateInfo/getRebateInfo")
    Result<Map<String, QueryTxRebateInfoRespVo>> getRebateInfo(@RequestBody List<QueryRebateInfoReqVo> queryRebateInfoReqVo);
}

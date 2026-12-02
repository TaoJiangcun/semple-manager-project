package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.feign.base.hystrix.XhsRebateInfoFeginServiceHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateInfoFeginService
 * @date 2024/8/21
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsRebateInfoFeginService",fallback = XhsRebateInfoFeginServiceHystrix.class,path = "/api")
public interface XhsRebateInfoFeginService {
    @PostMapping("/base/xhs/rebateInfo/updateEffectiveStatusById")
    Result<String> updateEffectiveStatusById(@RequestParam("id") Long id);

    @PostMapping("/base/xhs/rebateInfo/getRebateInfo")
    Result<GetRebateInfoRespVo> getRebateInfo(@RequestBody QueryRebateInfoReqVo queryRebateInfoReqVo);

    @GetMapping("/base/xhs/rebateInfo/find/queryBySubAdvertiserIds")
    Result<List<QueryXhsRebateInfoRespVo>> queryBySubAdvertiserIds(@RequestParam("custId") String custId, @RequestParam("advertiserAcctInfoIds") String advertiserAcctInfoIds);
}

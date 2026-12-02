package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.QueryFeiShuMessageCardInfoRespVo;
import com.semple.manager.feign.base.hystrix.CustomerReserveHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface FeiShuMessageCardInfoFeignService
 * @date 2024/9/18
 * @description  获取飞书消息模版
 */
@FeignClient(value = "semple-manager-gateway", contextId = "feiShuMessageCardInfoFeignService", fallback = CustomerReserveHystrix.class,path = "/api")
public interface FeiShuMessageCardInfoFeignService {
    @GetMapping("/base/feishuMessageCardInfo/find/internal/one")
    Result<QueryFeiShuMessageCardInfoRespVo> findInternalOne(
            @RequestParam(value = "corporateId") Long corporateId,
            @RequestParam(value = "messageCardTypeId") Long messageCardTypeId
    );
}

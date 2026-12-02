package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo;
import com.semple.manager.feign.base.hystrix.XhsGroupMessageHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName XhsGroupMessageFeignService
 * @Author feilong
 * @Date 2026/3/31 17:27
 * @Description
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsGroupMessageFeignService", fallback = XhsGroupMessageHystrix.class,path = "/api")
public interface XhsGroupMessageFeignService {

    /**
     * @Param corporateId
     * @Param groupMessageType
     * @Return com.semple.manager.utils.util.Result<com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo>
     * @Author feilong
     * @Date 2026/3/31 17:29
     * @Description 获取小红书群聊消息配置
     */
    @GetMapping("/base/xhs/groupMessage/queryXhsGroupMessage")
    Result<QueryXhsGroupMessageRespVo> queryXhsGroupMessage(@RequestParam(value = "corporateId", required = false)Long corporateId,
                                                            @RequestParam(value = "groupMessageType", required = false) Integer groupMessageType,
                                                            @RequestParam(value = "passphrase", required = false) String passphrase);
}

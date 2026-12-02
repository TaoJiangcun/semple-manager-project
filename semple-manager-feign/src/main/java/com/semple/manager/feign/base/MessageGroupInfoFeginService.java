package com.semple.manager.feign.base;


import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.feign.base.hystrix.MessageGroupInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "messageGroupInfoFeginService", fallback = MessageGroupInfoHystrix.class,path = "/api")
public interface MessageGroupInfoFeginService {



    @GetMapping("/base/messageGroupInfo/getMsgGroupInfo")
    Result<List<MessageGroupInfoRespVo>> getMsgGroupInfo(@RequestParam("corporateId") Long corporateId,
                                                         @RequestParam("messageTypeName") String messageTypeName,
                                                         @RequestParam(value = "platformId", required = false) String platformId);

}

package com.semple.manager.feign.base;


import com.semple.manager.base.vo.req.AddWechatXbotReqVo;
import com.semple.manager.base.vo.req.UpdateXbotRecordReqVo;
import com.semple.manager.base.vo.resp.QueryWechatXbotRespVo;
import com.semple.manager.base.vo.resp.WechatXbotRespVo;
import com.semple.manager.feign.base.hystrix.WechatXbotHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "wechatXbotFeginService", fallback = WechatXbotHystrix.class,path = "/api")
public interface WechatXbotFeginService {




    @GetMapping("/base/wechat/xbot/getWechatXbotConfig")
    Result<QueryWechatXbotRespVo> getWechatXbotConfig(@RequestParam(value = "ip", required = false) String ip,
                                                      @RequestParam(value = "wechatUserId",required = false) String wechatUserId,
                                                      @RequestParam(value = "clientId",required = false) Integer clientId);



    @PostMapping("/base/wechat/xbot/add")
    Result<Integer> add(@RequestBody AddWechatXbotReqVo reqVo);



    @PostMapping("/base/wechat/xbot/updateRecord")
    Result<Integer> updateRecord(@RequestBody UpdateXbotRecordReqVo reqVo);



    @GetMapping("/base/wechat/xbot/queryAll")
    Result<List<WechatXbotRespVo>> queryAll();
}

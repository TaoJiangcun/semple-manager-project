package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddWechatXbotReqVo;
import com.semple.manager.base.vo.req.UpdateXbotRecordReqVo;
import com.semple.manager.base.vo.resp.QueryWechatXbotRespVo;
import com.semple.manager.base.vo.resp.WechatXbotRespVo;
import com.semple.manager.feign.base.WechatXbotFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WechatXbotHystrix implements WechatXbotFeginService {

    @Override
    public Result<QueryWechatXbotRespVo> getWechatXbotConfig(String ip,String wechatUserId, Integer clientId) {
        return Result.error();
    }

    @Override
    public Result<Integer> add(AddWechatXbotReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateRecord(UpdateXbotRecordReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<List<WechatXbotRespVo>> queryAll() {
        return Result.error();
    }
}

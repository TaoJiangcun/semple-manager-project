package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo;
import com.semple.manager.feign.base.XhsGroupMessageFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName XhsGroupMessageHystrix
 * @Author feilong
 * @Date 2026/3/31 17:28
 * @Description
 */
@Component
public class XhsGroupMessageHystrix implements XhsGroupMessageFeignService {
    @Override
    public Result<QueryXhsGroupMessageRespVo> queryXhsGroupMessage(Long corporateId,Integer groupMessageType, String passphrase){
        return Result.error();
    }
}

package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.feign.base.MessageGroupInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MessageGroupInfoHystrix implements MessageGroupInfoFeginService {


    @Override
    public Result<List<MessageGroupInfoRespVo>> getMsgGroupInfo(Long corporateId, String messageTypeName, String platformId) {
        return Result.error();
    }
}

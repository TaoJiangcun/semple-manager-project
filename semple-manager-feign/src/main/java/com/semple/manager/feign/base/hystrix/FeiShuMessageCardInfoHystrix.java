package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.QueryFeiShuMessageCardInfoRespVo;
import com.semple.manager.feign.base.FeiShuMessageCardInfoFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * packageName com.semple.manager.feign.base.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuMessageCardInfoHystrix
 * @date 2024/9/18
 * @description 飞书消息卡片模版熔断
 */
@Component
public class FeiShuMessageCardInfoHystrix implements FeiShuMessageCardInfoFeignService {
    @Override
    public Result<QueryFeiShuMessageCardInfoRespVo> findInternalOne(Long corporateId, Long messageCardTypeId) {
        return Result.error();
    }
}

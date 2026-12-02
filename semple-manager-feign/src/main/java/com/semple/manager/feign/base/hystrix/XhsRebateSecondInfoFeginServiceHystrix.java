package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.feign.base.XhsRebateSecondInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * packageName com.semple.manager.feign.base.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInfoFeginServiceHystrix
 * @date 2024/8/21
 * @description TODO
 */
@Component
public class XhsRebateSecondInfoFeginServiceHystrix implements XhsRebateSecondInfoFeginService {
    @Override
    public Result<String> updateEffectiveStatusById(Long id) {
        return Result.error();
    }
    @Override
    public Result<List<QueryXhsRebateInfoRespVo>> queryBySubAdvertiserIds(Long agentId, String subAdvertiserIds) {
        return Result.error();
    }
}

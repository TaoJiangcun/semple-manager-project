package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetRebateInfoRespVo;
import com.semple.manager.feign.base.RebateInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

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
public class RebateInfoFeginServiceHystrix implements RebateInfoFeginService {
    @Override
    public Result<String> updateEffectiveStatusById(Long id) {
        return Result.error();
    }


    @Override
    public Result<Map<String,GetRebateInfoRespVo>> getRebateInfo(List<QueryRebateInfoReqVo> queryRebateInfoReqVo) {
        return Result.error();
    }
}

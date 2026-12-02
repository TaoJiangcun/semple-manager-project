package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.feign.base.XhsRebateInfoFeginService;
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
public class XhsRebateInfoFeginServiceHystrix implements XhsRebateInfoFeginService {
    @Override
    public Result<String> updateEffectiveStatusById(Long id) {
        return Result.error();
    }


    @Override
    public Result<GetRebateInfoRespVo> getRebateInfo(QueryRebateInfoReqVo queryRebateInfoReqVo) {
        return Result.error();
    }

    @Override
    public Result<List<QueryXhsRebateInfoRespVo>> queryBySubAdvertiserIds(String custId, String subAdvertiserIds) {
        return Result.error();
    }
}

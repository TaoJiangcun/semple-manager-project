package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.QueryRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.feign.base.TxRebateSecondInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class TxRebateSecondInfoHystrix implements TxRebateSecondInfoFeginService {

    @Override
    public Result<String> updateEffectiveStatusById(Long id) {
        return Result.error();
    }

    @Override
    public Result<Map<String, QueryTxRebateInfoRespVo>> getRebateInfo(List<QueryRebateSecondInfoReqVo> queryRebateSecondInfoReqVos) {
        return Result.error();
    }
}

package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.feign.base.TxRebateInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class TxRebateInfoHystrix implements TxRebateInfoFeginService {

    @Override
    public Result<String> updateEffectiveStatusById(Long id) {
        return Result.error();
    }

    @Override
    public Result<Map<String, QueryTxRebateInfoRespVo>> getRebateInfo(List<QueryRebateInfoReqVo> queryRebateInfoReqVo) {
        return Result.error();
    }
}

package com.semple.manager.feign.base.hystrix;


import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.tx.GetTxRebateSecondInfoRespVo;
import com.semple.manager.feign.base.TxTransRecordNewSecondaryFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
public class TxTransRecordNewSecondaryHystix implements TxTransRecordNewSecondaryFeignService {

    @Override
    public Result add(List<AddXhsTransRecordReqVo> list) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateStatus(String[] ids, int tranStatus, String reason) {
        return Result.error();
    }

    @Override
    public Result<Map<String, List<GetAdvRechargeRespVo>>> queryAdvRechagreList(List<Long> advertiserIds,Long agentId) {
        return Result.error();
    }

    @Override
    public Result<Map<String, Long>> getTranStatusCount(List<String> advertiserIds) {
        return Result.error();
    }

    @Override
    public Result<GetTxRebateSecondInfoRespVo> getRebateInfoByAgent(Long agentId, Date effectiveTime, Long industryClassId) {
        return Result.error();
    }

    @Override
    public Result<GetTxRebateInfoRespVo> getAcctHistoryRebate(Long advertiserId, Date effectiveTime) {
        return Result.error();
    }
}

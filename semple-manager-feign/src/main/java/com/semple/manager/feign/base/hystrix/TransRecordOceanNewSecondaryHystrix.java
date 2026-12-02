package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetAdvertiserAcctRebateInfoRespVo;
import com.semple.manager.base.vo.resp.GetRebateSecondInfoRespVo;
import com.semple.manager.feign.base.TransRecordOceanNewSecondaryFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
public class TransRecordOceanNewSecondaryHystrix implements TransRecordOceanNewSecondaryFeignService {


    @Override
    public Result add(List<AddTransRecordReqVo> list) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateStatus(String[] ids, int tranStatus, String reason) {
        return Result.error();
    }


    @Override
    public Result<Map<String, List<GetAdvRechargeRespVo>>> queryAdvRechagreList(List<Long> advertiserIds, Long agentId) {
        return Result.error();
    }

    @Override
    public Result<Map<String, Long>> getTranStatusCount(List<String> advertiserIds) {
        return Result.error();
    }

    @Override
    public Result<GetRebateSecondInfoRespVo> getRebateInfoByAgent(Long agentId, Date effectiveTime, Long systemTagId, Long acctTypeId, Long industryTypeId) {
        return Result.error();
    }

    @Override
    public Result<GetAdvertiserAcctRebateInfoRespVo> getAcctHistoryRebate(Long advertiserId, Date effectiveTime) {
        return Result.error();
    }
}

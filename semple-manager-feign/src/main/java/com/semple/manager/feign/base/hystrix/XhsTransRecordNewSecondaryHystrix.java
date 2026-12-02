package com.semple.manager.feign.base.hystrix;


import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetXhsRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsRebateSecondInfoRespVo;
import com.semple.manager.feign.base.XhsTransRecordNewSecondaryFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
public class XhsTransRecordNewSecondaryHystrix implements XhsTransRecordNewSecondaryFeignService {

    @Override
    public Result add(List<AddXhsTransRecordReqVo> list) {
        return Result.error();
    }


    @Override
    public Result<Integer> updateStatus(String[] ids, int tranStatus, String reason) {
        return Result.error();
    }

    @Override
    public Result<Map<String, List<GetAdvRechargeRespVo>>> queryAdvRechagreList(List<String> advertiserIds, Long agentId) {
        return Result.error();
    }

    @Override
    public Result<Map<String, Long>> getTranStatusCount(List<String> advertiserIds) {
        return Result.error();
    }

    @Override
    public Result<GetXhsRebateSecondInfoRespVo> getRebateInfoByAgent(Long agentId, Date effectiveTime, String subAdvertiserId) {
        return Result.error();
    }

    @Override
    public Result<GetXhsRebateInfoRespVo> getAcctHistoryRebate(String advertiserId, Date effectiveTime) {
        return Result.error();
    }
}

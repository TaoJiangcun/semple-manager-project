package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddWalletTransRecordReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransStatusSuccessReqVo;
import com.semple.manager.base.vo.resp.GetRechargeRespVo;
import com.semple.manager.base.vo.resp.GetWalletRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.feign.base.WalletTransRecordFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class WalletTransRecordHystrix implements WalletTransRecordFeginService {

    @Override
    public Result add(List<AddWalletTransRecordReqVo> reqVo) {
        return Result.error();
    }

    @Override
    public Result updateFailStatus(UpdateWalletTransRecordFailStatusReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result updateStatus(String[] ids, int tranStatus, String reason) {
        return Result.error();
    }

    @Override
    public Result<UpdateTransSuccessRespVo> updateSuccessStatus(UpdateWalletTransStatusReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<Map<String, List<GetWalletRechargeRespVo>>> queryRechagreList(List<Long> walletIds) {
        return Result.error();
    }
}

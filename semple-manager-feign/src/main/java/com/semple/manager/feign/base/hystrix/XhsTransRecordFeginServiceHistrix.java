package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordWalletDetailReqVo;
import com.semple.manager.base.vo.req.xhs.XhsUpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.feign.base.XhsTransRecordFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2026/5/22 18:34
 * @description:
 */
@Component
public class XhsTransRecordFeginServiceHistrix implements XhsTransRecordFeginService {

    @Override
    public Result add(List<AddXhsTransRecordReqVo> list) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateFailStatus(XhsUpdateTransRecordFailStatusReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateStatus(String[] ids, int tranStatus, String reason) {
        return Result.error();
    }

    @Override
    public Result<UpdateTransSuccessRespVo> updateSuccessStatus(UpdateTransStatusReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<Map<String, List<GetAdvRechargeRespVo>>> queryAdvRechagreList(List<String> advertiserIds) {
        return Result.error();
    }

    @Override
    public Result<Integer> getRecordStatus(String id) {
        return Result.error();
    }

    @Override
    public Result<Boolean> addXhsTransRecordWalletDetail(AddXhsTransRecordWalletDetailReqVo param) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateXhsTransRecordWalletStatus(Long id, Boolean isSuccess) {
        return Result.error();
    }
}

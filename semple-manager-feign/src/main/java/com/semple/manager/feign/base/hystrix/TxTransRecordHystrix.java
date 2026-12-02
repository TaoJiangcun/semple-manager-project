package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.UpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.req.xhs.XhsUpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.feign.base.TxTransRecordFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @ClassName TransRecordHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 10:53
 * @Version 1.0
 */
@Component
public class TxTransRecordHystrix implements TxTransRecordFeginService {


    @Override
    public Result add(List<AddXhsTransRecordReqVo> list) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateStatus(String[] ids, int tranStatus, String reason) {
        return Result.error();
    }

    @Override
    public Result<Integer> updateFailStatus(XhsUpdateTransRecordFailStatusReqVo reqVo) {
        return Result.error();
    }


    @Override
    public Result<UpdateTransSuccessRespVo> updateSuccessStatus(UpdateTransStatusReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<Map<String,List<GetAdvRechargeRespVo>>> queryAdvRechagreList(List<Long> advertiserIds) {
        return Result.error();
    }

    @Override
    public Result<Integer> getRecordStatus(String id) {
        return Result.error();
    }
}

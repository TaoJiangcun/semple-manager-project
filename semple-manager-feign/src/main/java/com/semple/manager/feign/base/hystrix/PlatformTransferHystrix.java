package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddPlatformTransferReqVo;
import com.semple.manager.base.vo.req.UpdatePlatformTransferReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.QeuryRechargeRecordRespVo;
import com.semple.manager.feign.base.PlatformTransferFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName PlatformTransferHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/17 10:50
 * @Version 1.0
 */
@Component
public class PlatformTransferHystrix implements PlatformTransferFeginService {

    @Override
    public Result add(AddPlatformTransferReqVo reqVo) {
        return Result.error();
    }


    @Override
    public Result batchInsert(List<AddPlatformTransferReqVo> list) {
        return Result.error();
    }

    @Override
    public Result batchUpdate(List<UpdatePlatformTransferReqVo> list) {
        return Result.error();
    }

    @Override
    public Result platformSendData() {
        return Result.error();
    }

    @Override
    public Result<QeuryRechargeRecordRespVo> queryRecharegeRecord(String id) {
        return Result.error();
    }

    @Override
    public Result<List<GetAdvRechargeRespVo>> queryAdvRechagreList(String advertiserId) {
        return Result.error();
    }

    @Override
    public Result<BigDecimal> queryRechargeTotalAmount(String reserveFund) {
        return Result.error();
    }
}

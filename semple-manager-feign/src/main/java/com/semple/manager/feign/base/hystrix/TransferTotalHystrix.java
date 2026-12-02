package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddTransferTotalReqVo;
import com.semple.manager.base.vo.req.GetNoTransferOrTransferIngReqVo;
import com.semple.manager.base.vo.req.UpdateTransferTotalStatusReqVo;
import com.semple.manager.base.vo.resp.GetTransferTotalRespVo;
import com.semple.manager.feign.base.TransferTotalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName TransferTotalHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/17 10:57
 * @Version 1.0
 */
@Component
public class TransferTotalHystrix implements TransferTotalFeginService {


    @Override
    public Result addTransferTotal(AddTransferTotalReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result updateTransferStatu(UpdateTransferTotalStatusReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<List<GetTransferTotalRespVo>> getNoTransferOrTransferIng(GetNoTransferOrTransferIngReqVo reqVo) {
        return Result.error();
    }
}

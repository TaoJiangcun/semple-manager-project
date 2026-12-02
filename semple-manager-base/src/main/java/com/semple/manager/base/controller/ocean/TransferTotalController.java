package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.TransferTotalService;
import com.semple.manager.base.vo.req.AddTransferTotalReqVo;
import com.semple.manager.base.vo.req.GetNoTransferOrTransferIngReqVo;
import com.semple.manager.base.vo.req.UpdateTransferTotalStatusReqVo;
import com.semple.manager.base.vo.resp.GetTransferTotalRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @ClassName TransferTotalController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/14 17:10
 * @Version 1.0
 */
@RestController
@RequestMapping("/transfer/total/")
@Slf4j
public class TransferTotalController {


    @Autowired
    private TransferTotalService transferTotalService;


    @PostMapping("add.do")
    public Result addTransferTotal(@RequestBody AddTransferTotalReqVo reqVo){
        return Result.success(transferTotalService.add(reqVo));
    }


    @PostMapping("updateTransferStatu.do")
    public Result updateTransferStatu(@RequestBody UpdateTransferTotalStatusReqVo reqVo){
        transferTotalService.updateTransferStatus(reqVo);
        return Result.success();
    }


    @PostMapping("getNoTransferOrTransferIng.do")
    public Result<List<GetTransferTotalRespVo>> getNoTransferOrTransferIng(@RequestBody GetNoTransferOrTransferIngReqVo reqVo){
        return Result.success(transferTotalService.getNoTransferOrTransferIng(reqVo.getAgent(),reqVo.getAccountType()));
    }
}

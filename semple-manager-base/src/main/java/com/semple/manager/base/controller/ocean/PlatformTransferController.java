package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.PlatformTransferService;
import com.semple.manager.base.vo.req.AddPlatformTransferReqVo;
import com.semple.manager.base.vo.req.PlatformTransferVo;
import com.semple.manager.base.vo.req.UpdatePlatformTransferReqVo;
import com.semple.manager.base.vo.req.UpdateStateReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.QeuryRechargeRecordRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName PlatformTransferController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/15 13:30
 * @Version 1.0
 */

@RestController
@RequestMapping("/transfer/platform/")
@Slf4j
public class PlatformTransferController {


    @Autowired
    private PlatformTransferService platformTransferService;



    @PostMapping("add.do")
    public Result add(@RequestBody AddPlatformTransferReqVo reqVo){
        return Result.success(platformTransferService.add(reqVo));
    }



    @PostMapping("batchInsert.do")
    public Result batchInsert(@RequestBody List<AddPlatformTransferReqVo> list){
        platformTransferService.batchInsert(list);
        return Result.success();
    }


    @PostMapping("batchUpdate.do")
    public Result batchUpdate(@RequestBody List<UpdatePlatformTransferReqVo> list){
        platformTransferService.batchUpdate(list);
        return Result.success();
    }


    @PostMapping("platformSendData.do")
    public Result platformSendData() {
        platformTransferService.platformSendData();
        return Result.success();
    }


    @PostMapping("queryRecharegeRecord.do")
    public Result<QeuryRechargeRecordRespVo> queryRecharegeRecord(@RequestParam("id") String id){
        return Result.success(platformTransferService.queryRecharegeRecord(id));
    }


    @PostMapping("platformReceiveData.do")
    public Result<Void> platformReceiveData(@RequestBody List<PlatformTransferVo> platformTransferVos){
        platformTransferService.platformReceiveData(platformTransferVos);
        return Result.success(null);
    }


    @PostMapping("queryAdvRechagreList.do")
    public Result<List<GetAdvRechargeRespVo>> queryAdvRechagreList(@RequestParam("advertiserId") String  advertiserId){
        return Result.success(platformTransferService.queryAdvRechagreList(advertiserId));
    }

    @PostMapping("updateState.do")
    public Result<Void> updateState(@RequestBody UpdateStateReqVo reqVo) {
        platformTransferService.updateState(reqVo.getId(),reqVo.getReason(), reqVo.getTranStatus());
        return Result.success(null);
    }

    @GetMapping("queryRechargeTotalAmount.do")
    public Result<BigDecimal> queryRechargeTotalAmount(@RequestParam("reserveFund") String reserveFund){
        return Result.success(platformTransferService.queryRechargeTotalAmount(reserveFund));
    }
}

package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.PlatformTransferDetailService;
import com.semple.manager.base.vo.req.AddPlatformTransferDetailReqVo;
import com.semple.manager.base.vo.req.PlatformTransferDetaillVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @ClassName PlatformTransferDetailController
 * @Description 平台交易明细接口
 * @Author aofaming
 * @Date 2024/5/17 17:35
 * @Version 1.0
 */

@RestController
@RequestMapping("/transfer/platform/detail/")
@Slf4j
public class PlatformTransferDetailController {


    @Autowired
    private PlatformTransferDetailService platformTransferDetailService;



    @PostMapping("add.do")
    public Result add(@RequestBody AddPlatformTransferDetailReqVo reqVo){
        return Result.success(platformTransferDetailService.add(reqVo));
    }


    @PostMapping("batchInsert.do")
    public Result batchInsert(@RequestBody List<AddPlatformTransferDetailReqVo> list){
        platformTransferDetailService.batchInsert(list);
        return Result.success();
    }
    @PostMapping("platformTransferDetailData.do")
    public Result platformTransferDetailData() {
        platformTransferDetailService.platformTransferDetailSendData();
        return Result.success();
    }

    @PostMapping("platformTransferDetailReceive.do")
    public Result platformTransferDetailReceive(@RequestBody List<PlatformTransferDetaillVo> platformTransferDetaillVos) {
        platformTransferDetailService.platformTransferDetailReceive(platformTransferDetaillVos);
        return Result.success();
    }


}

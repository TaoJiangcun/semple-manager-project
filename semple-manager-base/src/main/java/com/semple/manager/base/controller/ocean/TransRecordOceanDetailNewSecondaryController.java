package com.semple.manager.base.controller.ocean;


import com.semple.manager.base.service.ocean.TransRecordOceanDetailNewSecondaryService;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ocean/newSecondary/transDetail/")
public class TransRecordOceanDetailNewSecondaryController {


    private final TransRecordOceanDetailNewSecondaryService transRecordOceanNewSecondaryService;
    @PostMapping("batchInsert")
    public Result batchInsert(@RequestBody List<AddTransRecordDetailReqVo> list) {
        transRecordOceanNewSecondaryService.batchInsert(list);
        return Result.success();
    }



    @PostMapping("updateFrozenAmount")
    public Result  updateFrozenAmount(@RequestBody List<UpdateTranDetailFrozenAmountReqVo>  list){
        transRecordOceanNewSecondaryService.updateFrozenAmount(list);
        return Result.success();
    }
}

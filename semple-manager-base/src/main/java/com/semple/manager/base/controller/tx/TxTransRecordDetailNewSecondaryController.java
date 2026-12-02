package com.semple.manager.base.controller.tx;


import com.semple.manager.base.service.tx.TxTransRecordDetailNewSecondaryService;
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
@RequestMapping("/tx/newSecondary/transDetail/")
public class TxTransRecordDetailNewSecondaryController {

    private final TxTransRecordDetailNewSecondaryService txTransRecordDetailNewSecondaryService;


    /**
     * 更新冻结金额
     * @param list
     * @return
     */
    @PostMapping("updateFrozenAmount")
    public Result updateFrozenAmount(@RequestBody List<UpdateTranDetailFrozenAmountReqVo> list){
        txTransRecordDetailNewSecondaryService.updateFrozenAmount(list);
        return Result.success();
    }
}

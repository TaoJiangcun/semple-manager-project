package com.semple.manager.base.controller.xhs;

import com.semple.manager.base.service.xhs.XhsTransRecordDetailNewSecondaryService;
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
@RequestMapping("/xhs/newSecondary/transDetail/")
public class XhsTransRecordDetailNewSecondaryController {


    private final XhsTransRecordDetailNewSecondaryService xhsTransRecordDetailNewSecondaryService;



    /**
     * 更新冻结金额
     * @param list
     * @return
     */
    @PostMapping("updateFrozenAmount")
    public Result updateFrozenAmount(@RequestBody List<UpdateTranDetailFrozenAmountReqVo> list){
        xhsTransRecordDetailNewSecondaryService.updateFrozenAmount(list);
        return Result.success();
    }
}

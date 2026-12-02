package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.WalletTransRecordCapitalDetailService;
import com.semple.manager.base.vo.resp.WalletTransRecordCapitalDetailRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月11日 16:01
 * @description
 */
@RestController
@RequestMapping("/wallet/transRecordCapitalDetail")
public class WalletTransRecordCapitalDetailController {
    @Autowired
    private WalletTransRecordCapitalDetailService walletTransRecordCapitalDetailService;

    @GetMapping("/find/listByTranId")
    @PreAuthorize(prems = "walletTrans:detail")
    public Result<List<WalletTransRecordCapitalDetailRespVo>> findListByTranId(@RequestParam(value = "tranId")String tranId) {
        return Result.success(walletTransRecordCapitalDetailService.findListByTranId(tranId));
    }
}

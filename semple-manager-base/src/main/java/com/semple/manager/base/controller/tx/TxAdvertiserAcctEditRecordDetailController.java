package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.service.tx.TxAdvertiserAcctEditRecordDetailService;
import com.semple.manager.base.vo.resp.tx.QueryTxAdvertiserAcctEditRecordDetailRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author feilong
 * @date 2025年08月08日 17:42
 * @description
 */
@RestController
@RequestMapping("/tx/advertiserAcctEditRecordDetail")
public class TxAdvertiserAcctEditRecordDetailController {
    @Autowired
    private TxAdvertiserAcctEditRecordDetailService txAdvertiserAcctEditRecordDetailService;

    @GetMapping("/find/page")
    public Result<Page<QueryTxAdvertiserAcctEditRecordDetailRespVo>> findPage(
            @RequestParam("advertiserAcctEditRecordId") Long advertiserAcctEditRecordId,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(txAdvertiserAcctEditRecordDetailService.findPage(advertiserAcctEditRecordId, pageIndex, pageSize));
    }
}

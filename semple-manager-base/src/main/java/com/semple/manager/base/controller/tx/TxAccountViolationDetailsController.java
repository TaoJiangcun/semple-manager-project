package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.tx.TxAccountViolationDetailsService;
import com.semple.manager.base.vo.resp.tx.QueryTxAccountViolationDetailsRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxIllegalComplaintRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年12月02日 14:39
 * @description
 */
@RestController
@RequestMapping("/tx/accountViolationDetails")
public class TxAccountViolationDetailsController {
    @Autowired
    private TxAccountViolationDetailsService txAccountViolationDetailsService;

    @GetMapping("/sync")
    public Result<String> syncAccountViolationDetails(@RequestParam(value ="type", required = false )Integer type) {
        txAccountViolationDetailsService.syncAccountViolationDetails(type);
        return Result.success();
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "tx:accountViolationDetails")
    public Result<Page<QueryTxAccountViolationDetailsRespVo>> findPage(@RequestHeader Long corporateId,
                                                                       @RequestParam (value = "companyName", required = false) String companyName,
                                                                       @RequestParam (value = "orderId", required = false) String orderId,
                                                                       @DateTimeFormat (pattern = "yyyy-MM-dd")@RequestParam (value = "illegalTime", required = false) Date illegalTime,
                                                                       @DateTimeFormat (pattern = "yyyy-MM-dd")@RequestParam (value = "pushTime", required = false) Date pushTime,
                                                                       @RequestParam (value = "custId", required = false) String custId,@RequestParam (value = "responsId", required = false) String responsId,
                                                                       @RequestParam (value = "pageIndex", required = false, defaultValue = "1") Integer pageIndex,
                                                                       @RequestParam (value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        return Result.success(txAccountViolationDetailsService.findPage(corporateId, companyName,orderId, illegalTime, pushTime, custId, responsId, pageIndex, pageSize));
    }
}

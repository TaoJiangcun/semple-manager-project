package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.tx.TxIllegalComplaintService;
import com.semple.manager.base.vo.resp.tx.QueryTxIllegalComplaintRespVo;
import com.semple.manager.utils.util.Result;
import org.apache.ibatis.annotations.Param;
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
@RequestMapping("/tx/illegalComplaintController")
public class TxIllegalComplaintController {

    @Autowired
    private TxIllegalComplaintService txIllegalComplaintService;

    @GetMapping("/sync")
    public Result<String> syncIllegalComplaint(@RequestParam(value = "type", required = false)Integer type) {
        txIllegalComplaintService.syncIllegalComplaint(type);
        return Result.success();
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "tx:accountViolationDetails")
    public Result<Page<QueryTxIllegalComplaintRespVo>> findPage(@RequestHeader Long corporateId,
                                                                @RequestParam(value = "advertiserName", required = false) String advertiserName,
                                                                @RequestParam(value = "illegalOrderId", required = false) String illegalOrderId,
                                                                @DateTimeFormat (pattern = "yyyy-MM-dd") @RequestParam(value = "illegalTime", required = false) Date illegalTime,
                                                                @RequestParam(value = "complaintStatus", required = false) String complaintStatus, @RequestParam (value = "custId", required = false) String custId,
                                                                @RequestParam (value = "responsId", required = false) String responsId, @RequestParam (value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                @RequestParam (value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(txIllegalComplaintService.findPage(corporateId,advertiserName, illegalOrderId, illegalTime, complaintStatus, custId, responsId, pageIndex, pageSize));
    }
}

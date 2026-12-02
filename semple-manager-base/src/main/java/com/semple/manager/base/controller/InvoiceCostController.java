package com.semple.manager.base.controller;

import com.semple.manager.base.service.InvoiceCostService;
import com.semple.manager.base.vo.resp.QueryInvoiceCostRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月26日 11:49
 * @description
 */
@RestController
@RequestMapping("/invoiceCost")
public class InvoiceCostController {

    @Autowired
    private InvoiceCostService invoiceCostService;

    @GetMapping("/findList")
    public Result<List<QueryInvoiceCostRespVo>> findList() {
        return Result.success(invoiceCostService.findList());
    }
}

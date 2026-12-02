package com.semple.manager.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.InvoiceCost;
import com.semple.manager.base.vo.resp.QueryInvoiceCostRespVo;

import java.util.List;

public interface InvoiceCostService extends IService<InvoiceCost> {

    List<QueryInvoiceCostRespVo> findList();
}

package com.semple.manager.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.InvoiceCost;
import com.semple.manager.base.vo.resp.QueryInvoiceCostRespVo;

import java.util.List;

public interface InvoiceCostMapper extends BaseMapper<InvoiceCost> {
    List<QueryInvoiceCostRespVo> findList();
}

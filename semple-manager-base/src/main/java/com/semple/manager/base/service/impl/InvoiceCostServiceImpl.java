package com.semple.manager.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.InvoiceCost;
import com.semple.manager.base.mapper.InvoiceCostMapper;
import com.semple.manager.base.service.InvoiceCostService;
import com.semple.manager.base.vo.resp.QueryInvoiceCostRespVo;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author feilong
 * @date 2025年11月26日 11:41
 * @description
 */
@Service
public class InvoiceCostServiceImpl extends ServiceImpl<InvoiceCostMapper, InvoiceCost> implements InvoiceCostService {
    @Override
    public List<QueryInvoiceCostRespVo> findList() {
        return baseMapper.findList();
    }
}

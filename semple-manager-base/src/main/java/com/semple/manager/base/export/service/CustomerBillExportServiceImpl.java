package com.semple.manager.base.export.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportCustomerBillVo;
import com.semple.manager.base.bean.vo.ExportTransRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.CustomerBillService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.GetCustBillReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerBillRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerBillExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustomerBillService customerBillService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        GetCustBillReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), GetCustBillReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryCustomerBillRespVo> page = customerBillService.queryList(param);
        List<ExportCustomerBillVo> transRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportCustomerBillVo.class);
        Page<T> pageVO = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        pageVO.setPages(page.getPages());
        pageVO.setRecords(transRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

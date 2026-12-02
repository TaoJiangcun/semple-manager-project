package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerInvoiceInformatioService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.ocean.InvoiceInformatioPageReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerInvoiceInformatioRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportInvoiceInformationPageRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2026/2/10 14:52
 * @description:
 */
@Service
public class CustomerInvoiceInformationExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustomerInvoiceInformatioService customerInvoiceInformatioService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        InvoiceInformatioPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), InvoiceInformatioPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryCustomerInvoiceInformatioRespVo> page = customerInvoiceInformatioService.findPage(param);

        List<ExportInvoiceInformationPageRespVo> respVoList = BeanUtil.copyToList(page.getRecords(), ExportInvoiceInformationPageRespVo.class);
        respVoList.stream().forEach(x -> x.setInvoiceTitleTypeStr(ObjectUtil.equals(x.getInvoiceTitleType(), 1) ? "企业" : "个人"));

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(respVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

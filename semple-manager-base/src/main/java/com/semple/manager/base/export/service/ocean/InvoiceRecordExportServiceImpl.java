package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportInvoiceRecordVo;
import com.semple.manager.base.enums.InvoiceTitleType;
import com.semple.manager.base.enums.InvoiceTypeEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.InvoiceRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryInvoiceRecordReqVo;
import com.semple.manager.base.vo.resp.QueryInvoiceRecordRespVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/2/7 11:57
 * @description: 开票记录导出实现类
 */
@Service
public class InvoiceRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private InvoiceRecordService invoiceRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryInvoiceRecordReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryInvoiceRecordReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryInvoiceRecordRespVo> page = invoiceRecordService.findInvoiceRecordPage(param);

        List<ExportInvoiceRecordVo> invoiceRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportInvoiceRecordVo.class);
        invoiceRecordVoList.forEach(x -> {
            x.setInvoiceType(StringUtils.isNotBlank(x.getInvoiceType()) ? InvoiceTypeEnum.getByCode(Integer.valueOf(x.getInvoiceType())).getValue() : null);
            x.setInvoiceTitleType(StringUtils.isNotBlank(x.getInvoiceTitleType()) ? InvoiceTitleType.getByCode(Integer.valueOf(x.getInvoiceTitleType())).getValue() : null);
        });
        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(invoiceRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

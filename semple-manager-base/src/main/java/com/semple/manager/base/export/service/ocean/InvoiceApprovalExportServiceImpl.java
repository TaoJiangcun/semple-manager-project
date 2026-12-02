package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportInvoiceApprovalRecordVo;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.InvoiceTitleType;
import com.semple.manager.base.enums.InvoiceTypeEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.InvoiceApprovalService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.InvoiceApprovalPageReqVo;
import com.semple.manager.base.vo.resp.QueryInvoiceApprovalRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/4/17 16:46
 * @description: 开票申请导出
 */
@Service
public class InvoiceApprovalExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private InvoiceApprovalService invoiceApprovalService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        InvoiceApprovalPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), InvoiceApprovalPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryInvoiceApprovalRespVo> page = invoiceApprovalService.findInvoiceApprovalPage(param);

        List<ExportInvoiceApprovalRecordVo> invoiceApprovalRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportInvoiceApprovalRecordVo.class);
        invoiceApprovalRecordVoList.forEach(x -> {
            x.setApprovalSatusCode(x.getApprovalSatusCode() != null ? ApprovalStatusEnum.getByCode(x.getApprovalSatusCode()).getValue() : null);
            x.setAmountStr(x.getAmount().toPlainString());
            x.setInvoiceTypeStr(x.getInvoiceType() != null ? InvoiceTypeEnum.getByCode(x.getInvoiceType()).getValue() : null);
            x.setInvoiceTitleTypeStr(x.getInvoiceTitleType() != null ? InvoiceTitleType.getByCode(x.getInvoiceTitleType()).getValue() : null);
            x.setCreateTimeStr(DateUtil.format(x.getCreateTime(), DateUtils.DATETIME_SHORT_FORMAT));
            x.setTinNo(x.getTin());
            x.setCreateBy(x.getCreateUser());
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(invoiceApprovalRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

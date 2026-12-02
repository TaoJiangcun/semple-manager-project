package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportRedInvoiceApprovalRecordVo;
import com.semple.manager.base.enums.*;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.RedInvoiceApprovalService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryRedInvoiceRecordReqVo;
import com.semple.manager.base.vo.resp.QueryRedInvoiceApprovalRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.apache.commons.lang3.StringUtils;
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
public class RedInvoiceApprovalExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private RedInvoiceApprovalService redInvoiceApprovalService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryRedInvoiceRecordReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryRedInvoiceRecordReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryRedInvoiceApprovalRespVo> page = redInvoiceApprovalService.findRedInvoiceApprovalPage(param.getCorporateId(), param.getCustId(),
                param.getInvoiceTitleId(), param.getInvoiceSubject(), param.getApprovalStatusCode(), param.getAmount(),
                param.getBlueInvoiceNumber(), param.getRedInvoiceNum(), param.getId(),param.getStartDay(), param.getEndDay(), param.getPageIndex(), param.getPageSize());

        List<ExportRedInvoiceApprovalRecordVo> redInvoiceRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportRedInvoiceApprovalRecordVo.class);
        redInvoiceRecordVoList.forEach(x -> {
            x.setInvoiceTitleTypeStr(x.getInvoiceTitleType() != null ? InvoiceTitleType.getByCode(x.getInvoiceTitleType()).getValue() : null);
            x.setApprovalStatusCode(StringUtils.isNotBlank(x.getApprovalStatusCode()) ? ApprovalStatusEnum.getByCode(x.getApprovalStatusCode()).getValue() : null);
            x.setInvoiceMethod(StringUtils.isNotBlank(x.getInvoiceMethod()) ? RedInvoiceMethodEnum.getByCode(Integer.valueOf(x.getInvoiceMethod())).getValue() : null);
            x.setAmountStr(x.getAmount() != null ? x.getAmount().toPlainString() : null);
            x.setCreateTimeStr(x.getCreateTime() != null ? DateUtil.format(x.getCreateTime(), DateUtils.DATETIME_SHORT_FORMAT) : null);
        });
        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(redInvoiceRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

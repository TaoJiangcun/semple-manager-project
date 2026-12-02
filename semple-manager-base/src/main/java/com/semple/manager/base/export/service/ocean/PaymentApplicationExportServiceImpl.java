package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.PaymentApplicationApprovalService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.ocean.PaymentApplicationPageReqVo;
import com.semple.manager.base.vo.resp.QueryPaymentApplicationApprovalRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportPaymentApplicationRespVo;
import com.semple.manager.utils.util.JsonUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2026/2/10 14:52
 * @description:
 */
@Service
public class PaymentApplicationExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private PaymentApplicationApprovalService paymentApplicationApprovalService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        PaymentApplicationPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), PaymentApplicationPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryPaymentApplicationApprovalRespVo> page = paymentApplicationApprovalService.findPaymentApplicationApprovalList(param);

        List<ExportPaymentApplicationRespVo> respVoList = BeanUtil.copyToList(page.getRecords(), ExportPaymentApplicationRespVo.class);
        respVoList.stream().forEach(x -> {
            x.setApprovalStatusStr(ApprovalStatusEnum.getByCode(x.getApprovalStatusCode()).getValue());
            x.setPayBusinessType(ObjectUtil.equal(x.getPayBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? "对公" : "对私");
            x.setRecipientBusinessType(ObjectUtil.equal(x.getRecipientBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? "对公" : "对私");
            x.setAmountStr(x.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
            x.setApprovalTimeStr(DateUtil.format(x.getApprovalTime(), "yyyy-MM-dd HH:mm"));
            x.setPointStr(x.getTaxPoint() != null ? x.getTaxPoint().setScale(2, RoundingMode.HALF_UP).toPlainString() : "0");
            x.setPayAmountStr(x.getActualAmount() != null ? x.getActualAmount().setScale(2, RoundingMode.HALF_UP).toPlainString() : "0");
            x.setContractInfo(StringUtils.isNotBlank(x.getArchivedFiles()) ? JsonUtils.toList(x.getArchivedFiles(), String.class).stream().collect(Collectors.joining(",")) : null);
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(respVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

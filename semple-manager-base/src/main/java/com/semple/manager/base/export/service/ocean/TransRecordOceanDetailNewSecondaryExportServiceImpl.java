package com.semple.manager.base.export.service.ocean;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportNewSecondaryOrderByOceanDetailRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.TransRecordOceanNewSecondaryService;
import com.semple.manager.base.utils.RecordNewSecondaryCalculateUtil;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/10/31 09:41
 * @description: 巨量二代订单导出
 */
@Service
public class TransRecordOceanDetailNewSecondaryExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TransRecordOceanNewSecondaryService transRecordOceanNewSecondaryService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        SupplementOceanPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), SupplementOceanPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTransDetailRespVo> page = transRecordOceanNewSecondaryService.detailPage(param);

        List<ExportNewSecondaryOrderByOceanDetailRecordVo> list = new ArrayList<>();
        ExportNewSecondaryOrderByOceanDetailRecordVo vo = null;
        for (QueryTransDetailRespVo record : page.getRecords()) {
            vo = new ExportNewSecondaryOrderByOceanDetailRecordVo();
            vo.setTranId(String.valueOf(record.getTranId()));
            vo.setTranTime(record.getTranTime());
            vo.setTranType(record.getTranType());
            vo.setAdvertiserName(record.getAdvertiserName());
            vo.setAdvertiserId(record.getAdvertiserId());
            vo.setAmountStr(record.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setCustomerReserveName(record.getCustomerReserveName());
            vo.setCustomerReserveType(record.getCustomerReserveType());

            vo.setRebatePolicyStr(record.getRebatePolicy().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setRebateTypeName(record.getRebateTypeName());
            vo.setRebateAmountStr(record.getRebateAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());

            boolean isPublic = Boolean.TRUE.equals(record.getIsPublic());
            vo.setProfitCoefficient(toPlainStringOrZero(record.getProfitCoefficient()));
            vo.setConvertAmount(RecordNewSecondaryCalculateUtil.calculateConvertAmount(isPublic, toPlainStringOrNull(record.getRebateAmount()), record.getProfitCoefficient()).toPlainString());

            vo.setAgentRebatePolicy(record.getAgentRebatePolicy() != null ? record.getAgentRebatePolicy().toPlainString() : null);
            vo.setAgentRebateTypeName(record.getAgentRebateTypeName());
            vo.setAgentRebateAmount(record.getAgentRebateAmount() != null ? record.getAgentRebateAmount().toPlainString() : null);

            vo.setPreviousProfitAmount(RecordNewSecondaryCalculateUtil.calculatePreviousProfitAmount(isPublic, toPlainStringOrNull(record.getRebateAmount()), record.getAgentRebateAmount(), new BigDecimal(vo.getConvertAmount())).toPlainString());
            vo.setCustRebateAfterPolicy(toPlainStringOrZero(record.getRebateAfterPolicy()));
            vo.setRebateAfterTypeName(record.getRebateTypeName());
            vo.setCustRebateAfterAmount(RecordNewSecondaryCalculateUtil.calculateRebateAfterAmount(toPlainStringOrNull(record.getAmount()), toPlainStringOrNull(record.getRebatePolicy()), toPlainStringOrNull(record.getRebateAfterPolicy()), record.getRebateTypeName()).toPlainString());
            vo.setTaxPoint(isPublic ? RecordNewSecondaryCalculateUtil.TAX_POINT.toPlainString() : BigDecimal.ZERO.toPlainString());
            vo.setAfterTaxAmount(isPublic ? RecordNewSecondaryCalculateUtil.calculateAfterTaxAmount(new BigDecimal(vo.getCustRebateAfterAmount())).toPlainString() : BigDecimal.ZERO.toPlainString());
            vo.setAgentRebateAfterPolicy(toPlainStringOrZero(record.getAgentRebateAfterPolicy()));
            vo.setAgentRebateAfterTypeName(record.getAgentRebateTypeName());
            vo.setAgentRebateAfterAmount(RecordNewSecondaryCalculateUtil.calculateRebateAfterAmount(toPlainStringOrNull(record.getAmount()), toPlainStringOrNull(record.getAgentRebatePolicy()), toPlainStringOrNull(record.getAgentRebateAfterPolicy()), record.getAgentRebateTypeName()).toPlainString());
            vo.setAfterProfitAmount(RecordNewSecondaryCalculateUtil.calculateAfterProfitAmount(isPublic, new BigDecimal(vo.getAgentRebateAfterAmount()), new BigDecimal(vo.getCustRebateAfterAmount()), new BigDecimal(vo.getAfterTaxAmount())).toPlainString());

            //代理商利润
            BigDecimal agentProfit = RecordNewSecondaryCalculateUtil.calculateAgentProfit(new BigDecimal(vo.getPreviousProfitAmount()), new BigDecimal(vo.getAfterProfitAmount()), getTranType(record.getTranType()));
            vo.setAgentProfit(agentProfit.toPlainString());

            vo.setCustName(record.getCustName());
            vo.setResponsName(record.getResponsName() + "/" + record.getDeptName());
            vo.setBusinessName(record.getBusinessName());

            vo.setAgentName(record.getAgentName());
            vo.setAcctTypeClassName(record.getAcctTypeClassName());
            vo.setIndustryClassName(record.getIndustryClassName());
            vo.setSystemTagName(record.getSystemTagName());

            vo.setTranOutId(record.getTranOutId());

            //金额保留2位小数
            vo.setPreviousProfitAmount(new BigDecimal(vo.getPreviousProfitAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setConvertAmount(new BigDecimal(vo.getConvertAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setAfterTaxAmount(new BigDecimal(vo.getAfterTaxAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setAfterProfitAmount(new BigDecimal(vo.getAfterProfitAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setAgentProfit(new BigDecimal(vo.getAgentProfit()).setScale(2, RoundingMode.HALF_UP).toPlainString());

            list.add(vo);
        }

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

    private String toPlainStringOrZero(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO.toPlainString() : amount.stripTrailingZeros().toPlainString();
    }

    private String toPlainStringOrNull(BigDecimal amount) {
        return amount == null ? null : amount.toPlainString();
    }

    private Integer getTranType(String tranTypeName) {
        TransferTypeEnum transferTypeEnum = TransferTypeEnum.getByName(tranTypeName);
        return transferTypeEnum == null ? null : transferTypeEnum.getType();
    }

}

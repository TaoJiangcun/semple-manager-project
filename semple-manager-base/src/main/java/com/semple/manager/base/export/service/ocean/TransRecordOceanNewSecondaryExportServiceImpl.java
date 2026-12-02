package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportNewSecondaryOrderByOceanRecordVo;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderByOceanRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.TransRecordOceanNewSecondaryService;
import com.semple.manager.base.service.ocean.TransRecordOceanSecondaryService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/10/31 09:41
 * @description: 巨量二代订单导出
 */
@Service
public class TransRecordOceanNewSecondaryExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TransRecordOceanNewSecondaryService transRecordOceanNewSecondaryService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        SupplementOceanPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), SupplementOceanPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<EnterXhsOrderTransferRecordRespVo> page = transRecordOceanNewSecondaryService.supplementPage(param);

        List<ExportNewSecondaryOrderByOceanRecordVo> list = new ArrayList<>();
        ExportNewSecondaryOrderByOceanRecordVo vo = null;
        for (EnterXhsOrderTransferRecordRespVo record : page.getRecords()) {
            vo = new ExportNewSecondaryOrderByOceanRecordVo();
            vo.setTranTimeStr(record.getTransactionTime());
            vo.setTranTypeName(ObjectUtil.equal(record.getType(), 1) ? "充值" : ObjectUtil.equal(record.getType(), 2) ? "退款" : "转账");
            vo.setTranOutAdvId(record.getTranOutAdvId());
            vo.setTranOutAdvName(record.getTranOutAdvName());
            vo.setTranInAdvId(record.getTranInAdvId());
            vo.setTranInAdvName(record.getTranInAdvName());
            vo.setTranAmount(record.getAmount());
            vo.setRebateAmount(record.getPaymentAmount());
            vo.setRemainAmount(record.getRemainAmount());
            vo.setAgentRebateAmount(record.getAgentRebateAmount() != null ? record.getAgentRebateAmount().toPlainString() : null);
            vo.setAgentProfit(record.getAgentProfit() != null ? record.getAgentProfit().toPlainString() : null);
            vo.setCustName(record.getCustName());
            vo.setResponseName(record.getResponName() + "/" + record.getResponseDept());
            vo.setBusinessName(record.getBusinessName());
            vo.setIdStr(String.valueOf(record.getId()));
            vo.setTranStatusStr(TransferStatusEnum.getByStatus(record.getTranStatus()).getMsg());
            list.add(vo);
        }

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

}

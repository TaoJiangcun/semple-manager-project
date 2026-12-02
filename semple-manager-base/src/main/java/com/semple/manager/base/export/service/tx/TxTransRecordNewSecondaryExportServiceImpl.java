package com.semple.manager.base.export.service.tx;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportNewSecondaryOrderByTxRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxTransRecordNewSecondaryService;
import com.semple.manager.base.service.tx.TxTransRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/8/12 15:21
 * @description: 腾讯交易记录导出
 */

@Service
public class TxTransRecordNewSecondaryExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TxTransRecordNewSecondaryService txTransRecordNewSecondaryService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        SupplementOceanPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), SupplementOceanPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<EnterXhsOrderTransferRecordRespVo> page = txTransRecordNewSecondaryService.supplementPage(param);

        List<ExportNewSecondaryOrderByTxRecordVo> list = new ArrayList<>();
        ExportNewSecondaryOrderByTxRecordVo vo = null;
        for (EnterXhsOrderTransferRecordRespVo record : page.getRecords()) {
            vo = new ExportNewSecondaryOrderByTxRecordVo();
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
            vo.setOrderTypeStr(record.getOrderType() == 1 ? "自动交易" : "手动补录");
            vo.setTranStatusStr(TransferStatusEnum.getByStatus(record.getTranStatus()).getMsg());
            list.add(vo);
        }

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

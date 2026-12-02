package com.semple.manager.base.export.service.tx;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTxWalletDetailRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxWalletTransRecordDetailService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.tx.TxWalletSupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/11/7 15:52
 * @description: 腾讯钱包导出明细
 */
@Service
public class TxWalletTransRecordDetailExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private TxWalletTransRecordDetailService txWalletTransRecordDetailService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        TxWalletSupplementOceanPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), TxWalletSupplementOceanPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTransDetailRespVo> page = txWalletTransRecordDetailService.queryPage(param);

        List<ExportTxWalletDetailRecordVo> list = page.getRecords().stream().map(x -> {
            ExportTxWalletDetailRecordVo vo = new ExportTxWalletDetailRecordVo();
            vo.setTranTypeName(x.getTranType());
            vo.setAccountId(x.getAdvertiserId());
            vo.setAccountName(x.getAdvertiserName());
            vo.setTransactionAmount(x.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setRebateTypeName(x.getRebateTypeName());
            vo.setRebatePoint(x.getRebatePolicy().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setPaymentAmount(x.getRebateAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setCustName(x.getCustName());
            vo.setResponInfo(x.getResponsName() + "/" + x.getDeptName());
            vo.setFundAccountName(x.getCustomerReserveName());
            vo.setAgentName(x.getAgentName());
            vo.setRelationRechargeNo(x.getTranOutNo());
            return vo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

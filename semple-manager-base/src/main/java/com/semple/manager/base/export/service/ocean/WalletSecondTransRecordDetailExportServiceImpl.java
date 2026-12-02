package com.semple.manager.base.export.service.ocean;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportWalletSecondTransDetailRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.WalletSecondTransRecordDetailService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.ocean.WalletSecondTransRecordPageReqVo;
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
public class WalletSecondTransRecordDetailExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private WalletSecondTransRecordDetailService walletSecondTransRecordDetailService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        WalletSecondTransRecordPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), WalletSecondTransRecordPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTransDetailRespVo> page = walletSecondTransRecordDetailService.queryPage(param);

        List<ExportWalletSecondTransDetailRecordVo> list = page.getRecords().stream().map(x -> {
            ExportWalletSecondTransDetailRecordVo vo = new ExportWalletSecondTransDetailRecordVo();
            vo.setTransactionTime(x.getTranTime());
            vo.setTranTypeName(x.getTranType());
            vo.setAccountId(x.getAdvertiserId());
            vo.setAccountName(x.getAdvertiserName());
            vo.setTransactionAmount(x.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setRebateTypeName(x.getRebateTypeName());
            vo.setRebatePoint(x.getRebatePolicy().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setPaymentAmount(x.getRebateAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setCustName(x.getCustName());
            vo.setResponInfo(x.getResponsName() + "/" + x.getDeptName());
            vo.setCustomerReserveName(x.getCustomerReserveName());
            vo.setCustomerReserveType(x.getCustomerReserveType());
            vo.setAgentName(x.getAgentName());
            vo.setAcctTypeClassName(x.getAcctTypeClassName());
            vo.setSystemTagName(x.getSystemTagName());
            vo.setRelationRechargeNo(x.getTranOutId());
            return vo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

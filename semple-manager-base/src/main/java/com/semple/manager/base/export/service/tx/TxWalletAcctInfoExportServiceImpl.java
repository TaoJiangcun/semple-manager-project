package com.semple.manager.base.export.service.tx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTxTransRecordVo;
import com.semple.manager.base.bean.vo.ExportTxWalletAcctInfoRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxWalletAcctInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.tx.TxWalletAcctInfoPageReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletAcctInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年11月07日 16:47
 * @description
 */
@Service
public class TxWalletAcctInfoExportServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private TxWalletAcctInfoService txWalletAcctInfoService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        TxWalletAcctInfoPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), TxWalletAcctInfoPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTxWalletAcctInfoRespVo> page = txWalletAcctInfoService.findPage(param.getAssociatedWalletIds(), param.getCorporateId(), param.getPageIndex(), param.getPageSize());
        List<ExportTxWalletAcctInfoRecordVo> xhsTransRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportTxWalletAcctInfoRecordVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(xhsTransRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

package com.semple.manager.base.export.service.tx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTxWalletRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxWalletTransRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.tx.TxWalletSupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/11/7 15:52
 * @description: 腾讯钱包导出记录
 */
@Service
public class TxWalletTransRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TxWalletTransRecordService txWalletTransRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        TxWalletSupplementOceanPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), TxWalletSupplementOceanPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<EnterXhsOrderTransferRecordRespVo> page = txWalletTransRecordService.supplementPage(param);

        List<ExportTxWalletRecordVo> list = page.getRecords().stream().map(x -> {
            ExportTxWalletRecordVo vo = BeanUtil.copyProperties(x, ExportTxWalletRecordVo.class);
            vo.setTranTypeName(ObjectUtil.equal(x.getType(), 1) ? "充值" : "退款");
            vo.setOrderTypeStr(ObjectUtil.equal(x.getOrderType(), 1) ? "自动交易" : "手动补录");
            vo.setTranStatusStr(TransferStatusEnum.getByStatus(x.getTranStatus()).getMsg());
            vo.setResponInfo(x.getResponName() + "/" + x.getResponseDept());
            return vo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

}

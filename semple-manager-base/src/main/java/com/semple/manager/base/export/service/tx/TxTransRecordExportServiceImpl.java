package com.semple.manager.base.export.service.tx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTxTransRecordVo;
import com.semple.manager.base.bean.vo.ExportXhsTransRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxTransRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/8/12 15:21
 * @description: 腾讯交易记录导出
 */

@Service
public class TxTransRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TxTransRecordService txTransRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        SupplementPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), SupplementPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<EnterXhsOrderTransferRecordRespVo> page = txTransRecordService.supplementPage(param);

        List<ExportTxTransRecordVo> xhsTransRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportTxTransRecordVo.class);
        xhsTransRecordVoList.forEach(x -> {
            x.setTypeStr(ObjectUtil.equals(x.getType(), 1) ? "充值" : "退款");
            x.setResponInfo(x.getResponName() + "/" + x.getResponseDept());
            x.setOrderTypeStr(ObjectUtil.equals(x.getOrderType(), 1) ? "自动交易" : "手动补录");
            x.setTranStatusStr(TransferStatusEnum.getByStatus(x.getTranStatus()).getMsg());
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(xhsTransRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

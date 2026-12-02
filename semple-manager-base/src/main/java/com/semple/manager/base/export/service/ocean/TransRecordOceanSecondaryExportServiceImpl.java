package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderByOceanRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.TransRecordOceanSecondaryService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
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
public class TransRecordOceanSecondaryExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TransRecordOceanSecondaryService transRecordOceanSecondaryService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        SupplementOceanPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), SupplementOceanPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<EnterXhsOrderTransferRecordRespVo> page = transRecordOceanSecondaryService.supplementPage(param);

        List<ExportSecondaryOrderByOceanRecordVo> list = new ArrayList<>();
        ExportSecondaryOrderByOceanRecordVo vo = null;
        for (EnterXhsOrderTransferRecordRespVo record : page.getRecords()) {
            vo = new ExportSecondaryOrderByOceanRecordVo();
            vo.setTranTimeStr(record.getTransactionTime());
            vo.setTranTypeName(ObjectUtil.equal(record.getType(), 1) ? "充值" : "退款");
            vo.setAccountName(record.getAdvertiserName());
            vo.setAccountId(record.getAdvertiserId());
            vo.setTranAmount(record.getAmount());
            vo.setRebateAmount(record.getPaymentAmount());
            vo.setCustName(record.getCustName());
            vo.setResponseName(record.getResponName() + "/" + record.getResponseDept());
            vo.setIdStr(String.valueOf(record.getId()));
            vo.setChangeReserveStr(ObjectUtil.equal(record.getChangeReserve(), 1) ? "扣除" : "不扣除");
            list.add(vo);
        }

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

}

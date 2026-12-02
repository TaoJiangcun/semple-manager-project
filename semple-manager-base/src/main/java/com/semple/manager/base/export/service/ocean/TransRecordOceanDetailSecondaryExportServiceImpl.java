package com.semple.manager.base.export.service.ocean;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderByOceanDetailRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.TransRecordOceanDetailSecondaryService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
public class TransRecordOceanDetailSecondaryExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TransRecordOceanDetailSecondaryService transRecordOceanDetailSecondaryService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        SupplementOceanPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), SupplementOceanPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTransDetailRespVo> page = transRecordOceanDetailSecondaryService.queryPage(param);

        List<ExportSecondaryOrderByOceanDetailRecordVo> list = new ArrayList<>();
        ExportSecondaryOrderByOceanDetailRecordVo vo = null;
        for (QueryTransDetailRespVo record : page.getRecords()) {
            vo = new ExportSecondaryOrderByOceanDetailRecordVo();
            vo.setTranTime(record.getTranTime());
            vo.setTranType(record.getTranType());
            vo.setAdvertiserName(record.getAdvertiserName());
            vo.setAdvertiserId(record.getAdvertiserId());
            vo.setAmountStr(record.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setRebatePolicyStr(record.getRebatePolicy().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setRebateTypeName(record.getRebateTypeName());
            vo.setRebateAmountStr(record.getRebateAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setCustName(record.getCustName());
            vo.setResponsName(record.getResponsName() + "/" + record.getDeptName());
            vo.setCustomerReserveName(record.getCustomerReserveName());
            vo.setAgentName(record.getAgentName());
            vo.setAcctTypeClassName(record.getAcctTypeClassName());
            vo.setIndustryClassName(record.getIndustryClassName());
            vo.setSystemTagName(record.getSystemTagName());
            vo.setTranOutId(record.getTranOutId());
            list.add(vo);
        }

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

}

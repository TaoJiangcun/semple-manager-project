package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportOceanConsumeReportRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.OceanConsumeReportService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.OceanConsumeReportReqVo;
import com.semple.manager.base.vo.resp.OceanConsumeReportStatisticsRespVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/6/20 11:23
 * @description: 巨量广告账户消耗导出
 */
@Service
public class OceanConsumeReportExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private OceanConsumeReportService oceanConsumeReportService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        OceanConsumeReportReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), OceanConsumeReportReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());

        Page<OceanConsumeReportStatisticsRespVo> page = null;
        if (param.getExportType() == 1) {
            page = oceanConsumeReportService.pageList(param);
        } else {
            param.setCustId(null);
            param.setCompanyId(null);
            param.setCompanyName(null);
            param.setAdvertiserName(null);
            page = oceanConsumeReportService.detailList(param);
        }

        List<ExportOceanConsumeReportRecordVo> customerRefundCashRecordVoList = page.getRecords().stream().map(x -> {
            ExportOceanConsumeReportRecordVo recordVo = BeanUtil.copyProperties(x, ExportOceanConsumeReportRecordVo.class);
            recordVo.setAdvertiserIdStr(String.valueOf(x.getAdvertiserId()));
            recordVo.setCompanyIdStr(String.valueOf(x.getCompanyId()));
            recordVo.setResponsStr(StringUtils.isNoneBlank(x.getResponsName(), x.getResponsDept()) ? x.getResponsName().concat("/").concat(x.getResponsDept()) : null);
            recordVo.setCostStr(x.getCost().toPlainString());
            recordVo.setGrantCostStr(x.getGrantCost().toPlainString());
            recordVo.setNoGrantCostStr(x.getNoGrantCost().toPlainString());
            //recordVo.setRefundAmountStr(x.getRefundAmount().toPlainString());
            return recordVo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(customerRefundCashRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

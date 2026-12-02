package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportOceanConsumeReportRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsConsumeReportRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsConsumeReportService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.OceanConsumeReportReqVo;
import com.semple.manager.base.vo.req.xhs.XhsConsumeReportReqVo;
import com.semple.manager.base.vo.resp.OceanConsumeReportStatisticsRespVo;
import com.semple.manager.base.vo.resp.XhsConsumeReportStatisticsRespVo;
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
public class XhsConsumeReportExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private XhsConsumeReportService xhsConsumeReportService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsConsumeReportReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsConsumeReportReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());

        Page<XhsConsumeReportStatisticsRespVo> page = null;
        if (param.getExportType() == 1) {
            page = xhsConsumeReportService.queryPage(param);
        } else {
            param.setCustId(null);
            param.setOpenSubject(null);
            param.setSubAdvertiserName(null);
            page = xhsConsumeReportService.detailList(param);
        }
        List<ExportXhsConsumeReportRecordVo> customerRefundCashRecordVoList = page.getRecords().stream().map(x -> {
            ExportXhsConsumeReportRecordVo recordVo = BeanUtil.copyProperties(x, ExportXhsConsumeReportRecordVo.class);
            recordVo.setResponsStr(StringUtils.isNoneBlank(x.getResponsName(), x.getResponsDept()) ? x.getResponsName().concat("/").concat(x.getResponsDept()) : null);
            recordVo.setFee(x.getFee().toPlainString());
            return recordVo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(customerRefundCashRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

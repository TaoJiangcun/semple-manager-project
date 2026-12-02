package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportXhsTransDetailVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsAveragePointRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsConsumeReportRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsAveragePointService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.XhsAveragePointReqVo;
import com.semple.manager.base.vo.resp.XhsConsumeReportStatisticsRespVo;
import com.semple.manager.report.vo.resp.XhsAveragePointRespVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年09月16日 10:46
 * @description
 */
@Service
public class XhsAveragePointExportServiceImpl  extends AbstractExtendStrategy {
    @Autowired
    private XhsAveragePointService xhsAveragePointService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsAveragePointReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsAveragePointReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<XhsAveragePointRespVo> page = xhsAveragePointService.getXhsAveragePointsPage(param.getCorporateId(), param.getStartDate(), param.getEndDate(), param.getTimeType(), param.getPageIndex(), param.getPageSize());
        List<ExportXhsAveragePointRecordVo> exportXhsAveragePointRecordVos = BeanUtil.copyToList(page.getRecords(), ExportXhsAveragePointRecordVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportXhsAveragePointRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

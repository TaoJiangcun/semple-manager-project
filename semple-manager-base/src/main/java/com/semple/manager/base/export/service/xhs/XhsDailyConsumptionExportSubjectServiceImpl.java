package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.xhs.vo.ExportXhsDailyConsumption3kSubjectRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsDailyConsumptionRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsDailyConsumptionSubjectRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsDailyConsumptionService;
import com.semple.manager.base.service.xhs.XhsDailyConsumptionSubjectService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.XhsDailyConsumptionReqVo;
import com.semple.manager.base.vo.req.xhs.XhsDailyConsumptionSubjectReqVo;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionRespVo;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionSubjectRespVo;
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
public class XhsDailyConsumptionExportSubjectServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private XhsDailyConsumptionSubjectService xhsDailyConsumptionSubjectService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsDailyConsumptionSubjectReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsDailyConsumptionSubjectReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<XhsDailyConsumptionSubjectRespVo> page = xhsDailyConsumptionSubjectService.getXhsDailyConsumptionSubjectPage(param.getCorporateId(), param.getStartDate(), param.getEndDate(), param.getType(), param.getPageIndex(), param.getPageSize());
        Page<T> pageVO = buildPageVO(page);
        if (param.getType() == 1) {
            List<ExportXhsDailyConsumptionSubjectRecordVo> exportXhsAveragePointRecordVos = BeanUtil.copyToList(page.getRecords(), ExportXhsDailyConsumptionSubjectRecordVo.class);
            pageVO.setRecords(exportXhsAveragePointRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        } else {
            List<ExportXhsDailyConsumption3kSubjectRecordVo> exportXhsAveragePointRecordVos = BeanUtil.copyToList(page.getRecords(), ExportXhsDailyConsumption3kSubjectRecordVo.class);
            pageVO.setRecords(exportXhsAveragePointRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        }
        return pageVO;
    }
}

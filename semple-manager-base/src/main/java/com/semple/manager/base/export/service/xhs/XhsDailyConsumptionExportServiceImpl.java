package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.xhs.vo.ExportXhsAveragePointRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsDailyConsumptionRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsAveragePointService;
import com.semple.manager.base.service.xhs.XhsDailyConsumptionService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.XhsAveragePointReqVo;
import com.semple.manager.base.vo.req.xhs.XhsDailyConsumptionReqVo;
import com.semple.manager.report.vo.resp.XhsAveragePointRespVo;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionRespVo;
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
public class XhsDailyConsumptionExportServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private XhsDailyConsumptionService xhsDailyConsumptionService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsDailyConsumptionReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsDailyConsumptionReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<XhsDailyConsumptionRespVo> page = xhsDailyConsumptionService.getXhsDailyConsumptionListPage(param.getCorporateId(), param.getStartDate(), param.getEndDate(), param.getTimeType(), param.getPageIndex(), param.getPageSize());
        List<ExportXhsDailyConsumptionRecordVo> exportXhsAveragePointRecordVos = BeanUtil.copyToList(page.getRecords(), ExportXhsDailyConsumptionRecordVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportXhsAveragePointRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

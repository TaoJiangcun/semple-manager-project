package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportXhsReportDarkSpotAssessmentVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.XhsReportDarkSpotDataReqVo;
import com.semple.manager.feign.report.XhsReportDarkSpotAssessmentFeignService;
import com.semple.manager.report.vo.XhsReportDarkSpotAssessmentRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2026/2/27 16:19
 * @description:
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class XhsReportDarkSpotAssessmentExportServiceImpl extends AbstractExtendStrategy {

    private final XhsReportDarkSpotAssessmentFeignService xhsReportDarkSpotAssessmentFeignService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsReportDarkSpotDataReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsReportDarkSpotDataReqVo.class);

        Result<XhsReportDarkSpotAssessmentRespVo> dataResult = xhsReportDarkSpotAssessmentFeignService.getData(param.getSortField(), param.getSortType());
        log.info("远程查询暗点考核结果：{}", JSONUtil.toJsonStr(dataResult));
        if (!"000000".equals(dataResult.getCode()) || dataResult.getData() == null || CollectionUtil.isEmpty(dataResult.getData().getDataList())) {
            return new Page<>(1, 5000, 0);
        }

        XhsReportDarkSpotAssessmentRespVo vo = dataResult.getData();
        List<XhsReportDarkSpotAssessmentRespVo.DarkSpot> list = vo.getDataList();

        List<ExportXhsReportDarkSpotAssessmentVo> retList = new ArrayList<>();
        ExportXhsReportDarkSpotAssessmentVo retVo = null;

        for (XhsReportDarkSpotAssessmentRespVo.DarkSpot darkSpot : list) {
            retVo = new ExportXhsReportDarkSpotAssessmentVo();
            retVo.setIndustryTypeName(darkSpot.getIndustryTypeName());
            retVo.setIndustryAttributeName(darkSpot.getIndustryAttributeName());
            retVo.setData1(darkSpot.getData1().setScale(2, RoundingMode.HALF_UP).toPlainString());
            retVo.setData2(darkSpot.getData2().setScale(2, RoundingMode.HALF_UP).toPlainString());
            retVo.setData3(darkSpot.getData3().setScale(2, RoundingMode.HALF_UP).toPlainString());
            retVo.setData4(darkSpot.getData4().setScale(2, RoundingMode.HALF_UP).toPlainString());
            retVo.setData5(String.valueOf(darkSpot.getData5()));
            retVo.setData6(String.valueOf(darkSpot.getData6()));
            retVo.setData7(darkSpot.getData7());
            retVo.setData8(darkSpot.getData8());
            retList.add(retVo);
        }

        Page<T> pageVO = new Page<>(1, 5000, list.size());
        pageVO.setPages(1);
        pageVO.setRecords(retList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

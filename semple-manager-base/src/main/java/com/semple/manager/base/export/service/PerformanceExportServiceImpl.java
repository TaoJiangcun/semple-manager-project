package com.semple.manager.base.export.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.core.constants.enums.PeriodType;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.PerformanceExportMapper;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.PerformanceExportReqVo;
import com.semple.manager.base.vo.resp.ocean.ExportPerformanceAcctCostRankRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportPerformanceFirstSubjectRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportPerformanceNewAcctRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportPerformanceNewSubjectRespVo;
import com.semple.manager.report.vo.resp.AcctCostRespVo;
import com.semple.manager.report.vo.resp.FirstRechargeSubjectRespVo;
import com.semple.manager.report.vo.resp.NewAcctRespVo;
import com.semple.manager.report.vo.resp.NewSubjectRespVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2026/1/28 10:36
 * @description:
 */
@Service
@Slf4j
public class PerformanceExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private PerformanceExportMapper performanceExportMapper;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        PerformanceExportReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), PerformanceExportReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());

        if (StringUtils.isBlank(param.getPeriodType())) {
            param.setPeriodType(PeriodType.TODAY.getCode());
        }

        Page pageReqvo = new Page(param.getPageIndex(), param.getPageSize());

        if (param.getQueryType() == 1) {
            return buildAcctCostPage(pageReqvo, param);

        } else if (param.getQueryType() == 2) {
            return buildFirstRechargeSubjectPage(pageReqvo, param);

        } else if (param.getQueryType() == 3) {
            return buildNewSubjectPage(pageReqvo, param);

        } else {
            return buildNewAcctPage(pageReqvo, param);
        }
    }


    public <T> Page<T> buildAcctCostPage(Page pageReqvo, PerformanceExportReqVo param) {
        Page<AcctCostRespVo> page = performanceExportMapper.queryAcctCostRank(pageReqvo, param);

        List<ExportPerformanceAcctCostRankRespVo> list = page.getRecords().stream().map(x -> {
            ExportPerformanceAcctCostRankRespVo vo = new ExportPerformanceAcctCostRankRespVo();
            vo.setRank(String.valueOf(x.getRowNum()));
            vo.setUserName(x.getUserName());
            vo.setCost(x.getAcctTotalCost());
            vo.setOnYear(x.getAcctTotalCostYearonYear());
            vo.setSequential(x.getAcctTotalCostMonthonMonth());
            return vo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

    public <T> Page<T> buildFirstRechargeSubjectPage(Page pageReqvo, PerformanceExportReqVo param) {
        Page<FirstRechargeSubjectRespVo> page = performanceExportMapper.queryFirstRechargeSubjectRank(pageReqvo, param);

        List<ExportPerformanceFirstSubjectRespVo> list = page.getRecords().stream().map(x -> {
            ExportPerformanceFirstSubjectRespVo vo = new ExportPerformanceFirstSubjectRespVo();
            vo.setRank(String.valueOf(x.getRowNum()));
            vo.setUserName(x.getUserName());
            vo.setNum(String.valueOf(x.getFirtRechargeSubjectCount()));
            vo.setOnYear(x.getFirtRechargeSubjectCountYearonYear());
            vo.setSequential(x.getFirtRechargeSubjectCountMonthonMonth());
            return vo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

    public <T> Page<T> buildNewSubjectPage(Page pageReqvo, PerformanceExportReqVo param) {
        Page<NewSubjectRespVo> page = performanceExportMapper.queryNewSubjectRank(pageReqvo, param);

        List<ExportPerformanceNewSubjectRespVo> list = page.getRecords().stream().map(x -> {
            ExportPerformanceNewSubjectRespVo vo = new ExportPerformanceNewSubjectRespVo();
            vo.setRank(String.valueOf(x.getRowNum()));
            vo.setUserName(x.getUserName());
            vo.setNum(String.valueOf(x.getNewSubjectCount()));
            vo.setOnYear(x.getNewSubjectCountYearonYear());
            vo.setSequential(x.getNewSubjectCountMonthonMonth());
            return vo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

    public <T> Page<T> buildNewAcctPage(Page pageReqvo, PerformanceExportReqVo param) {
        Page<NewAcctRespVo> page = performanceExportMapper.queryNewAcctRank(pageReqvo, param);

        List<ExportPerformanceNewAcctRespVo> list = page.getRecords().stream().map(x -> {
            ExportPerformanceNewAcctRespVo vo = new ExportPerformanceNewAcctRespVo();
            vo.setRank(String.valueOf(x.getRowNum()));
            vo.setUserName(x.getUserName());
            vo.setNum(String.valueOf(x.getNewAcctCount()));
            vo.setOnYear(x.getNewAcctCountYearonyear());
            vo.setSequential(x.getNewAcctCountMonthonMonth());
            return vo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

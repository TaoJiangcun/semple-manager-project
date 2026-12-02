package com.semple.manager.base.export.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportAgentReserveAcctTranDetailVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.AgentReserveAcctService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryAgentReserveAcctTranDetailReqVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveAcctTranDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgentReserveAcctTranDetailExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private AgentReserveAcctService agentReserveAcctService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryAgentReserveAcctTranDetailReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryAgentReserveAcctTranDetailReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryAgentReserveAcctTranDetailRespVo> page = agentReserveAcctService.queryTranDetailList(param);
        List<ExportAgentReserveAcctTranDetailVo> exportList = BeanUtil.copyToList(page.getRecords(), ExportAgentReserveAcctTranDetailVo.class);
        exportList.forEach(x->x.setIdStr(x.getId().toString()));

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

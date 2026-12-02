package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportRebateSecondInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.RebateSecondInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.RebateSecondInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RebateSecondInfoExportServiceImpl extends AbstractExtendStrategy {



    @Autowired
    private RebateSecondInfoService rebateSecondInfoService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryRebateSecondInfoReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryRebateSecondInfoReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<RebateSecondInfoRespVo> page = rebateSecondInfoService.findAll(param.getPageIndex(),param.getPageSize(),param.getCorporateId(), param.getAgentId(), param.getId(), param.getEffectiveStatus());
        List<ExportRebateSecondInfoVo> rebateInfoList = BeanUtil.copyToList(page.getRecords(), ExportRebateSecondInfoVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(rebateInfoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

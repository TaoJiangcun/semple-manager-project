package com.semple.manager.base.export.service.xhs;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.xhs.vo.ExportXhsRebateInfoVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsRebateSecondInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsRebateInfoService;
import com.semple.manager.base.service.xhs.XhsRebateSecondInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.XhsRebateInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondInfoRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class XhsRebateSecondInfoExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private XhsRebateSecondInfoService xhsRebateSecondInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsRebateSecondInfoReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsRebateSecondInfoReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryXhsRebateSecondInfoRespVo> page = xhsRebateSecondInfoService.findPage(param);
        List<ExportXhsRebateSecondInfoVo> rebateInfoList = new ArrayList<>();
        for (QueryXhsRebateSecondInfoRespVo queryXhsRebateSecondInfoRespVo : page.getRecords()) {
            ExportXhsRebateSecondInfoVo exportRebateInfo = new ExportXhsRebateSecondInfoVo();
            exportRebateInfo.setId(queryXhsRebateSecondInfoRespVo.getId() + "");
            exportRebateInfo.setAgentName(queryXhsRebateSecondInfoRespVo.getAgentName());
            exportRebateInfo.setEffectiveTime(DateUtils.dateTimeToStr(queryXhsRebateSecondInfoRespVo.getEffectiveTime(), "yyyy-MM-dd HH:mm:ss"));
            exportRebateInfo.setRebateTypeName(queryXhsRebateSecondInfoRespVo.getRebateTypeName());
            exportRebateInfo.setSubAdvertiserName(queryXhsRebateSecondInfoRespVo.getSubAdvertiserName());
            exportRebateInfo.setSubAdvertiserId(queryXhsRebateSecondInfoRespVo.getSubAdvertiserId());
            exportRebateInfo.setCreateName(queryXhsRebateSecondInfoRespVo.getCreateName());
            exportRebateInfo.setPublicPolicy(queryXhsRebateSecondInfoRespVo.getPublicPolicy());
            exportRebateInfo.setPrivatePolicy(queryXhsRebateSecondInfoRespVo.getPrivatePolicy());
            exportRebateInfo.setPublicAfter(queryXhsRebateSecondInfoRespVo.getPublicAfter());
            exportRebateInfo.setPrivateAfter(queryXhsRebateSecondInfoRespVo.getPrivateAfter());
            rebateInfoList.add(exportRebateInfo);
        }

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(rebateInfoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

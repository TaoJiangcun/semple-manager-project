package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.xhs.vo.ExportXhsRebateInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsRebateInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.XhsRebateInfoReqVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class XhsRebateInfoExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private XhsRebateInfoService xhsRebateInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsRebateInfoReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsRebateInfoReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryXhsRebateInfoRespVo> page = xhsRebateInfoService.findPage(param);
        List<ExportXhsRebateInfoVo> rebateInfoList = new ArrayList<>();
        for (QueryXhsRebateInfoRespVo queryXhsRebateInfoRespVo : page.getRecords()) {
            ExportXhsRebateInfoVo exportRebateInfo = new ExportXhsRebateInfoVo();
            exportRebateInfo.setId(queryXhsRebateInfoRespVo.getId() + "");
            exportRebateInfo.setCustName(queryXhsRebateInfoRespVo.getCustName());
            exportRebateInfo.setEffectiveTime(DateUtils.dateTimeToStr(queryXhsRebateInfoRespVo.getEffectiveTime(), "yyyy-MM-dd HH:mm:ss"));
            exportRebateInfo.setAgentName(queryXhsRebateInfoRespVo.getAgentName());
            exportRebateInfo.setRebateTypeName(queryXhsRebateInfoRespVo.getRebateTypeName());
            exportRebateInfo.setSubAdvertiserName(queryXhsRebateInfoRespVo.getSubAdvertiserName());
            exportRebateInfo.setSubAdvertiserId(queryXhsRebateInfoRespVo.getSubAdvertiserId());
            exportRebateInfo.setCreateName(queryXhsRebateInfoRespVo.getCreateName());
            exportRebateInfo.setPublicPolicy(queryXhsRebateInfoRespVo.getPublicPolicy());
            exportRebateInfo.setPrivatePolicy(queryXhsRebateInfoRespVo.getPrivatePolicy());
            exportRebateInfo.setPublicAfter(queryXhsRebateInfoRespVo.getPublicAfter());
            exportRebateInfo.setPrivateAfter(queryXhsRebateInfoRespVo.getPrivateAfter());
            rebateInfoList.add(exportRebateInfo);
        }

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(rebateInfoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

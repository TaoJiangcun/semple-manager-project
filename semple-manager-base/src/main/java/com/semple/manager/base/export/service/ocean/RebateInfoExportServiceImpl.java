package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportRebateInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.RebateInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryRebateInforReqVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RebateInfoExportServiceImpl extends AbstractExtendStrategy {



    @Autowired
    private RebateInfoService rebateInfoService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryRebateInforReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryRebateInforReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<RebateInfoRespVo> page = rebateInfoService.findAll(param);
        List<ExportRebateInfoVo> rebateInfoList = BeanUtil.copyToList(page.getRecords(), ExportRebateInfoVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(rebateInfoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

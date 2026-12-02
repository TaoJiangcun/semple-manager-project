package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportServiceSettleRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.ServiceFeesSettleService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QuerySettleListReqVo;
import com.semple.manager.base.vo.resp.SettleListRespVo;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@Slf4j
public class ServiceFeesSettleExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private ServiceFeesSettleService serviceFeesSettleService;


    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        log.info("运营结算 账户导出参数 reqVO:{}", JsonUtils.toJson(reqVO));
        QuerySettleListReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QuerySettleListReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<SettleListRespVo> page = serviceFeesSettleService.queryList(param);
        List<ExportServiceSettleRecordVo> exportServiceSettleList = BeanUtil.copyToList(page.getRecords(), ExportServiceSettleRecordVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportServiceSettleList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

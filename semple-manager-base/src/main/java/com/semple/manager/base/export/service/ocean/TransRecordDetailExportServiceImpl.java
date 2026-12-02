package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTransDetailVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.TransRecordDetailService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/2/7 11:04
 * @description: 交易明细导出实现类
 */
@Service
public class TransRecordDetailExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TransRecordDetailService transRecordDetailService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryTransRecordListReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryTransRecordListReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTransDetailRespVo> page = transRecordDetailService.queryPage(param);
        List<ExportTransDetailVo> exportTransDetailVoList = BeanUtil.copyToList(page.getRecords(), ExportTransDetailVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportTransDetailVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

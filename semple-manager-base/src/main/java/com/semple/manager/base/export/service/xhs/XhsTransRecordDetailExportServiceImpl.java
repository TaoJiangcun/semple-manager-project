package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportXhsTransDetailVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsTransRecordDetailService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年07月11日 10:18
 * @description
 */
@Service
public class XhsTransRecordDetailExportServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private XhsTransRecordDetailService xhsTransRecordDetailService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        SupplementPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), SupplementPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + " 00:00:00" : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + " 23:59:59" : null);
        Page<QueryTransDetailRespVo> page = xhsTransRecordDetailService.queryPage(param);
        List<ExportXhsTransDetailVo> exportXhsTransDetailVos = BeanUtil.copyToList(page.getRecords(), ExportXhsTransDetailVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportXhsTransDetailVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

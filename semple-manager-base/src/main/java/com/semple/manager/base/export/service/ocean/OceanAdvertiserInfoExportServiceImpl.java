package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportOceanAdvertiserInfoRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.OceanAdvertiserInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryOceanAdvertiserInfoReqVo;
import com.semple.manager.base.vo.resp.QueryOceanAdvertiserInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年06月04日 17:30
 * @description
 */
@Service
public class OceanAdvertiserInfoExportServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private OceanAdvertiserInfoService oceanAdvertiserInfoService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryOceanAdvertiserInfoReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryOceanAdvertiserInfoReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        // 同步钱包广告主关联信息
        oceanAdvertiserInfoService.syncOceanAdvertiserInfo(param.getCorporateId());
        Page<QueryOceanAdvertiserInfoRespVo> page = oceanAdvertiserInfoService.findPage(param.getCorporateId(), null, param.getWalletIds(), param.getPageIndex(), param.getPageSize());
        List<ExportOceanAdvertiserInfoRecordVo> exportOceanAdvertiserInfoRecordVos = BeanUtil.copyToList(page.getRecords(), ExportOceanAdvertiserInfoRecordVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportOceanAdvertiserInfoRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

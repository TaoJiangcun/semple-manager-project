package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderByKwaiRecordVo;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderByTencentRecordVo;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderCommonRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.TransRecordSecondaryService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.TransRecordSecondaryPageReqVo;
import com.semple.manager.base.vo.resp.TransRecordSecondaryPageRespVo;
import com.semple.manager.utils.util.GlobalConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/7/22 15:38
 * @description: 二代订单导出
 */
@Service
public class TransRecordSecondaryExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TransRecordSecondaryService transRecordSecondaryService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        TransRecordSecondaryPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), TransRecordSecondaryPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<TransRecordSecondaryPageRespVo> page = transRecordSecondaryService.pageList(param);

        List<? extends ExportSecondaryOrderCommonRecordVo> list;
        if (ObjectUtil.equal(param.getPlatformId(), GlobalConstant.PLATFORM_KUAISHOU_ID)) {
            list = BeanUtil.copyToList(page.getRecords(), ExportSecondaryOrderByKwaiRecordVo.class);
        } else if (ObjectUtil.equal(param.getPlatformId(), GlobalConstant.PLATFORM_TENCENT_ID)) {
            list = BeanUtil.copyToList(page.getRecords(), ExportSecondaryOrderByTencentRecordVo.class);
        } else {
            list = BeanUtil.copyToList(page.getRecords(), ExportSecondaryOrderCommonRecordVo.class);
        }

        // 公共字段处理
        list.forEach(x -> {
            x.setIdStr(x.getId().toString());
            x.setTranTimeStr(DateUtil.formatDateTime(x.getTranTime()));
            x.setCreateTimeStr(DateUtil.formatDateTime(x.getCreateTime()));
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

}

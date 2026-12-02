package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportAdvancesApprovalRecordVo;
import com.semple.manager.base.enums.AdvancesCollectionTypeEnum;
import com.semple.manager.base.enums.AdvancesStatusEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.AdvancesApprovalService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryAdvancesInfoPageReqVo;
import com.semple.manager.base.vo.resp.ExportAdvancesInfoDataDetailRespVo;
import com.semple.manager.base.vo.resp.QueryAdvancesInfoDataDetailRespVo;
import com.semple.manager.base.vo.resp.QueryAdvancesInfoRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2026年03月27日 11:06
 * @classname AdvancesInfoDataDetailExportServiceImpl
 * @description 垫款明细数据明细导出
 */
@Service
public class AdvancesInfoDataDetailExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private AdvancesApprovalService advancesApprovalService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryAdvancesInfoPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryAdvancesInfoPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryAdvancesInfoDataDetailRespVo> page = advancesApprovalService.queryAdvancesInfoDataDetailPage(param);

        List<ExportAdvancesInfoDataDetailRespVo> exportAdvancesInfoDataDetailRespVos = BeanUtil.copyToList(page.getRecords(), ExportAdvancesInfoDataDetailRespVo.class);
        exportAdvancesInfoDataDetailRespVos.forEach(x -> {
            x.setAdvancesStatusDesc(x.getAdvancesStatus() != null ? AdvancesStatusEnum.getByCode(x.getAdvancesStatus()).getValue() : "");
            x.setAmountStr(x.getAmount().compareTo(new BigDecimal(100000000)) < 0 ? x.getAmount().toPlainString():"无限制");
            x.setUsedAdvancesAmountStr(x.getUsedAdvancesAmount().toString());
            x.setUnUsedAdvancesAmountStr(x.getUnUsedAdvancesAmount().compareTo(new BigDecimal(100000000))<0 ? x.getUnUsedAdvancesAmount().toString():"无限制");
            x.setOverdueNumStr(x.getOverdueNum().toString());

        });
        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportAdvancesInfoDataDetailRespVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;    }
}

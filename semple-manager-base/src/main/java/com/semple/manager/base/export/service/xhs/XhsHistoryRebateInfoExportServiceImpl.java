package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportXhsHistoryRebateInfoRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsRebateInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryHistoryRebateInfoExportReqVo;
import com.semple.manager.base.vo.resp.QueryHistoryRebateInfoRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/2/7 10:36
 * @description: 客户列表导出实现类
 */
@Service
public class XhsHistoryRebateInfoExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private XhsRebateInfoService xhsRebateInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryHistoryRebateInfoExportReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryHistoryRebateInfoExportReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryHistoryRebateInfoRespVo> page = xhsRebateInfoService.queryHistoryRebateInfo(param);
        List<ExportXhsHistoryRebateInfoRecordVo> exportHistoryRebateInfoRecordVos = BeanUtil.copyToList(page.getRecords(), ExportXhsHistoryRebateInfoRecordVo.class);
        exportHistoryRebateInfoRecordVos.forEach(x -> {
            x.setResponsName(x.getResponsName() + "/" + x.getDeptName());
            x.setPublicPolicyStr(x.getPublicPolicy().setScale(2, RoundingMode.HALF_UP).toPlainString());
            x.setPublicAfterStr(x.getPublicAfter().setScale(2, RoundingMode.HALF_UP).toPlainString());
            x.setPrivatePolicyStr(x.getPrivatePolicy().setScale(2, RoundingMode.HALF_UP).toPlainString());
            x.setPrivateAfterStr(x.getPrivateAfter().setScale(2, RoundingMode.HALF_UP).toPlainString());
            x.setEffectiveTimeStr(x.getEffectiveTime() != null ? DateUtils.dateTimeToStr(x.getEffectiveTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS) : null);
            x.setEndTimeStr(x.getEndTime() != null ? DateUtils.dateTimeToStr(x.getEndTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS) : null);
        });
        Page<T> pageVO = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        pageVO.setPages(page.getPages());
        pageVO.setRecords(exportHistoryRebateInfoRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

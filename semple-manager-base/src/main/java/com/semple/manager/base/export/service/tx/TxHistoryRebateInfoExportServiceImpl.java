package com.semple.manager.base.export.service.tx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTxHistoryRebateInfoRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxAdvertiserAcctRebateInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryTxHistoryRebateInfoExportReqVo;
import com.semple.manager.base.vo.resp.QueryTxHistoryRebateInfoRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/2/7 10:36
 * @description: 客户列表导出实现类
 */
@Service
public class TxHistoryRebateInfoExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TxAdvertiserAcctRebateInfoService txAdvertiserAcctRebateInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryTxHistoryRebateInfoExportReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryTxHistoryRebateInfoExportReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTxHistoryRebateInfoRespVo> page = txAdvertiserAcctRebateInfoService.queryHistoryRebateInfo(param.getCorporateId(), param.getAdvertiserId(), param.getStartTime(), param.getEndTime(), param.getPageIndex(), param.getPageSize());
        List<ExportTxHistoryRebateInfoRecordVo> exportHistoryRebateInfoRecordVos = BeanUtil.copyToList(page.getRecords(), ExportTxHistoryRebateInfoRecordVo.class);
        exportHistoryRebateInfoRecordVos.forEach(x -> {
            x.setEffectiveTimeStr(x.getEffectiveTime() != null ? DateUtils.dateTimeToStr(x.getEffectiveTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS) : null);
            x.setEndTimeStr(x.getEndTime() != null ? DateUtils.dateTimeToStr(x.getEndTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS) : null);
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportHistoryRebateInfoRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

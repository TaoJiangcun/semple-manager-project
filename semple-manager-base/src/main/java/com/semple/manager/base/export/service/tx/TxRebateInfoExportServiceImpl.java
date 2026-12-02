package com.semple.manager.base.export.service.tx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTxRebateInfoVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsDailyConsumption3kSubjectRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsDailyConsumptionSubjectRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsRebateInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxRebateInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.tx.TxRebateInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsDailyConsumptionSubjectReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionSubjectRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TxRebateInfoExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private TxRebateInfoService txRebateInfoService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        TxRebateInfoReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), TxRebateInfoReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTxRebateInfoRespVo> page = txRebateInfoService.findPage(param);
        List<ExportTxRebateInfoVo> rebateInfoList = BeanUtil.copyToList(page.getRecords(), ExportTxRebateInfoVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(rebateInfoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

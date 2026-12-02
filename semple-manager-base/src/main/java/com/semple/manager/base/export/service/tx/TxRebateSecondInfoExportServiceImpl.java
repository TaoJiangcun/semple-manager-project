package com.semple.manager.base.export.service.tx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTxRebateInfoVo;
import com.semple.manager.base.bean.vo.ExportTxRebateSecondInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxRebateInfoService;
import com.semple.manager.base.service.tx.TxRebateSecondInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.tx.TxRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.TxRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateSecondInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TxRebateSecondInfoExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private TxRebateSecondInfoService txRebateSecondInfoService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        TxRebateSecondInfoReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), TxRebateSecondInfoReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTxRebateSecondInfoRespVo> page = txRebateSecondInfoService.findPage(param);
        List<ExportTxRebateSecondInfoVo> rebateInfoList = BeanUtil.copyToList(page.getRecords(), ExportTxRebateSecondInfoVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(rebateInfoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

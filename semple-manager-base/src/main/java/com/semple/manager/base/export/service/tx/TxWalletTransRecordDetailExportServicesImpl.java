package com.semple.manager.base.export.service.tx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportWalletTransRecordDetailVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxWalletTransRecordDetailService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.tx.TxWalletSupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TxWalletTransRecordDetailExportServicesImpl extends AbstractExtendStrategy {


    @Autowired
    private TxWalletTransRecordDetailService txWalletTransRecordDetailService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        TxWalletSupplementOceanPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), TxWalletSupplementOceanPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTransDetailRespVo> page = txWalletTransRecordDetailService.queryPage(param);
        List<ExportWalletTransRecordDetailVo> exportTransDetailVoList = BeanUtil.copyToList(page.getRecords(), ExportWalletTransRecordDetailVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportTransDetailVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportWalletTransRecordDetailVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.WalletTransRecordDetailService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.WalletTransRecordExportReqVo;
import com.semple.manager.base.vo.resp.WalletTransRecordDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年07月10日 18:20
 * @description
 */
@Service
public class WalletTransRecordDetailExportServicesImpl extends AbstractExtendStrategy {
    @Autowired
    private WalletTransRecordDetailService walletTransRecordDetailService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        WalletTransRecordExportReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), WalletTransRecordExportReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<WalletTransRecordDetailRespVo> page = walletTransRecordDetailService.findPage(param);
        List<ExportWalletTransRecordDetailVo> exportTransDetailVoList = BeanUtil.copyToList(page.getRecords(), ExportWalletTransRecordDetailVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportTransDetailVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

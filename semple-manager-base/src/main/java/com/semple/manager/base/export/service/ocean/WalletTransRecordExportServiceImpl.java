package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportWalletTransRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.WalletTransRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.WalletTransRecordExportReqVo;
import com.semple.manager.base.vo.resp.WalletTransRecordRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年03月13日 10:26
 * @description
 */
@Service
public class WalletTransRecordExportServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private WalletTransRecordService walletTransRecordService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        WalletTransRecordExportReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), WalletTransRecordExportReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<WalletTransRecordRespVo> page = walletTransRecordService.exportList(param);
        List<ExportWalletTransRecordVo> transRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportWalletTransRecordVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(transRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

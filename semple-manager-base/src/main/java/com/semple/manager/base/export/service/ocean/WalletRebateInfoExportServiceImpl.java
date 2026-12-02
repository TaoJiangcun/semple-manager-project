package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportWalletRebateInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.WalletRebateInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.WalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.WalletRebateInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WalletRebateInfoExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private WalletRebateInfoService walletRebateInfoService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        WalletRebateInfoReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), WalletRebateInfoReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<WalletRebateInfoRespVo> page = walletRebateInfoService.findPage(param);
        List<ExportWalletRebateInfoVo> rebateInfoList = BeanUtil.copyToList(page.getRecords(), ExportWalletRebateInfoVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(rebateInfoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

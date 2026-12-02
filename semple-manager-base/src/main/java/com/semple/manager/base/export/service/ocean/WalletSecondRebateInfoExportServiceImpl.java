package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportWalletSecondRebateInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.WalletSecondRebateInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.ocean.WalletRebateInfoPageReqVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/12/19 18:09
 * @description: 巨量二代钱包返点导出
 */
@Service
public class WalletSecondRebateInfoExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private WalletSecondRebateInfoService walletSecondRebateInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        WalletRebateInfoPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), WalletRebateInfoPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<TxWalletRebateInfoRespVo> page = walletSecondRebateInfoService.findPage(param);

        List<ExportWalletSecondRebateInfoVo> list = new ArrayList<>();
        ExportWalletSecondRebateInfoVo vo = null;
        for (TxWalletRebateInfoRespVo record : page.getRecords()) {
            vo = new ExportWalletSecondRebateInfoVo();
            vo.setId(record.getId());
            vo.setCustName(record.getCustName());
            vo.setWalletName(record.getWalletName());
            vo.setEffectiveTime(DateUtil.formatDateTime(record.getEffectiveTime()));
            vo.setRebateTypeName(record.getRebateTypeName());
            vo.setPublicPolicy(record.getPublicPolicy().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setPublicAfter(record.getPublicAfter().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setPrivatePolicy(record.getPrivatePolicy().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setPrivateAfter(record.getPrivateAfter().setScale(2, RoundingMode.HALF_UP).toPlainString());
            vo.setAgentName(record.getAgentName());
            vo.setAcctTypeName(record.getAcctTypeName());
            vo.setTag(record.getTag());
            vo.setCreateBy(record.getCreateBy());
            list.add(vo);
        }

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

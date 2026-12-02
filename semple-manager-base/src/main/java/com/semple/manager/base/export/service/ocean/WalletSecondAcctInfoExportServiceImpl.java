package com.semple.manager.base.export.service.ocean;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportWalletSecondAcctInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.WalletSecondAcctInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.ocean.WalletSecondAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.ocean.WalletSecondAcctInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/12/2 18:09
 * @description: 巨量二代钱包导出
 */
@Service
public class WalletSecondAcctInfoExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private WalletSecondAcctInfoService walletSecondAcctInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        WalletSecondAcctInfoPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), WalletSecondAcctInfoPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<WalletSecondAcctInfoRespVo> page = walletSecondAcctInfoService.pageList(param);

        List<ExportWalletSecondAcctInfoVo> list = new ArrayList<>();
        ExportWalletSecondAcctInfoVo vo = null;
        for (WalletSecondAcctInfoRespVo record : page.getRecords()) {
            vo = new ExportWalletSecondAcctInfoVo();
            vo.setWalletIdStr(record.getWalletId().toString());
            vo.setWalletName(record.getWalletName());
            vo.setCustName(record.getCustName());
            vo.setResponsInfo(record.getResponsName() + "/" + record.getDeptName());
            vo.setAgentName(record.getAgentName());
            vo.setAcctTypeNames(record.getAcctTypeNames());
            vo.setTagNames(record.getTagNames());
            vo.setRebateTypeName(record.getRebateTypeName());
            vo.setPublicPolicyStr(record.getPublicPolicy() != null ? record.getPublicPolicy().setScale(2, RoundingMode.HALF_UP).toPlainString() : "");
            vo.setPrivatePolicyStr(record.getPrivatePolicy() != null ? record.getPrivatePolicy().setScale(2, RoundingMode.HALF_UP).toPlainString() : "");
            vo.setPublicAfterStr(record.getPublicAfter() != null ? record.getPublicAfter().setScale(2, RoundingMode.HALF_UP).toPlainString() : "");
            vo.setPrivateAfterStr(record.getPrivateAfter() != null ? record.getPrivateAfter().setScale(2, RoundingMode.HALF_UP).toPlainString() : "");
            list.add(vo);
        }

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

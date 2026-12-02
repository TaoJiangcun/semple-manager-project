package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportWalletSecondTransRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.WalletSecondTransRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.ocean.WalletSecondTransRecordPageReqVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/11/7 15:52
 * @description: 腾讯钱包导出记录
 */
@Service
public class WalletSecondTransRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private WalletSecondTransRecordService walletSecondTransRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        WalletSecondTransRecordPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), WalletSecondTransRecordPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<EnterXhsOrderTransferRecordRespVo> page = walletSecondTransRecordService.supplementPage(param);

        List<ExportWalletSecondTransRecordVo> list = page.getRecords().stream().map(x -> {
            ExportWalletSecondTransRecordVo vo = BeanUtil.copyProperties(x, ExportWalletSecondTransRecordVo.class);
            vo.setTransNo(String.valueOf(x.getId()));
            vo.setTranTypeName(ObjectUtil.equal(x.getType(), 1) ? "充值" : "退款");
            vo.setChangeReserveStr(ObjectUtil.equal(x.getChangeReserve(), 1) ? "扣除" : "不扣除");
            vo.setResponInfo(x.getResponName() + "/" + x.getResponseDept());
            return vo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

}

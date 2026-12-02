package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.xhs.vo.ExportXhsBalanceDayAccountRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsBalanceDayAccountService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayAccountReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsBalanceDayAccountRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2026/1/7 15:05
 * @description:
 */
@Service
public class XhsBalanceDayAccountExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private XhsBalanceDayAccountService xhsBalanceDayAccountService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsBalanceDayAccountReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsBalanceDayAccountReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<XhsBalanceDayAccountRespVo> page = xhsBalanceDayAccountService.pageList(param);
        List<ExportXhsBalanceDayAccountRecordVo> exportXhsBalanceDayAccountRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportXhsBalanceDayAccountRecordVo.class);

        exportXhsBalanceDayAccountRecordVoList.forEach(x -> {
            x.setResponsInfo(x.getResponsName() + "/" + x.getResponsDept());
            x.setBalanceStr(x.getBalance().setScale(2, RoundingMode.HALF_UP).toPlainString());
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportXhsBalanceDayAccountRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

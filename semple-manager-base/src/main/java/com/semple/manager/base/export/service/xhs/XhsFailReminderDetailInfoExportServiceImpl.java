package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportXhsFailReminderInfoDetailRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsFailReminderInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.XhsFailReminderInfoDetailPageReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsFailReminderInfoDetailPageRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2026/3/27 10:06
 * @description: 小红书不达标提醒
 */
@Service
public class XhsFailReminderDetailInfoExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private XhsFailReminderInfoService xhsFailReminderInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsFailReminderInfoDetailPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsFailReminderInfoDetailPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<XhsFailReminderInfoDetailPageRespVo> page = xhsFailReminderInfoService.detailPage(param);

        List<ExportXhsFailReminderInfoDetailRecordVo> list = BeanUtil.copyToList(page.getRecords(), ExportXhsFailReminderInfoDetailRecordVo.class);
        list.forEach(x -> {
            x.setCustInfos(x.getCustAndResponseList().stream().collect(Collectors.joining(",")));
            x.setTotalCostStr(x.getTotalCost().setScale(2, RoundingMode.HALF_UP).toPlainString());
            x.setAverageCostStr(x.getAverageCost().setScale(2, RoundingMode.HALF_UP).toPlainString());
        });
        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

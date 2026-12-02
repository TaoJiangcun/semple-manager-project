package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportAdvancesApprovalRecordVo;
import com.semple.manager.base.enums.AdvancesStatusEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.AdvancesApprovalService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryAdvancesInfoPageReqVo;
import com.semple.manager.base.vo.resp.QueryAdvancesInfoRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/4/21 14:03
 * @description: 垫款明细导出
 */
@Service
public class AdvancesApprovalExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private AdvancesApprovalService adancesApprovalService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        QueryAdvancesInfoPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryAdvancesInfoPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryAdvancesInfoRespVo> page = adancesApprovalService.queryAdvancesInfoPage(param);

        List<ExportAdvancesApprovalRecordVo> advancesApprovalRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportAdvancesApprovalRecordVo.class);
        advancesApprovalRecordVoList.forEach(x -> {
            x.setAdvancesStatusStr(x.getAdvancesStatus() != null ? AdvancesStatusEnum.getByCode(x.getAdvancesStatus()).getValue() : null);
            String amountAStr = x.getAmount().compareTo(new BigDecimal("100000000")) == 0 ? "无限制" : x.getAmount().toPlainString();
            x.setAdvancesAmountStr(amountAStr);
            x.setAdvancesTimeStr(queryNextTaskTime(x.getReturnTimeType(), x.getReturnTime(), x.getAdvancesType(), DateUtil.format(x.getNextTaskTime(), DateUtils.DATETIME_SHORT_FORMAT)));
            x.setNoAdvanceTimeStr(formatNoAdvanceTime(x.getNoAdvanceType(), x.getNoAdvanceTime()));

            String collectionTypeStr;
            if (ObjectUtil.isEmpty(x.getExpectedPaymentTime())) {
                collectionTypeStr = "截止到应回款时间";
            } else {
                switch (x.getReturnTimeType()) {
                    case 3:
                        String[] monthArr = x.getExpectedPaymentTime().split("_");
                        collectionTypeStr = "截止到上" + monthArr[0] + "月" + monthArr[1] + "日";
                        break;
                    case 2:
                        String[] weekArr = x.getExpectedPaymentTime().split("_");
                        collectionTypeStr = "截止到上" + weekArr[0] + "周周" + weekArr[1];
                        break;
                    default:
                        collectionTypeStr = "截止到上" + x.getExpectedPaymentTime() + "日";
                        break;
                }
            }
            x.setCollectionTypeStr(collectionTypeStr);

            x.setStartTimeStr(DateUtil.format(x.getStartTime(), DateUtils.DATETIME_SHORT_FORMAT));
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(advancesApprovalRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

    /**
     * 格式化非垫款时间
     *
     * @param noAdvanceType 非垫款时间类型
     * @param noAdvanceTime 非垫款时间
     * @return 非垫款时间展示文本
     */
    private String formatNoAdvanceTime(Integer noAdvanceType, String noAdvanceTime) {
        if (ObjectUtil.isEmpty(noAdvanceTime)) {
            return null;
        }
        if (ObjectUtil.equal(noAdvanceType, 1)) {
            return "每月" + noAdvanceTime.replace("_", ", ") + "号";
        }

        StringBuilder weekDays = new StringBuilder();
        for (String day : noAdvanceTime.split("_")) {
            if (weekDays.length() > 0) {
                weekDays.append(", ");
            }
            // 将前端保存的星期简写转换为完整中文星期
            switch (day) {
                case "一":
                    weekDays.append("周一");
                    break;
                case "二":
                    weekDays.append("周二");
                    break;
                case "三":
                    weekDays.append("周三");
                    break;
                case "四":
                    weekDays.append("周四");
                    break;
                case "五":
                    weekDays.append("周五");
                    break;
                case "六":
                    weekDays.append("周六");
                    break;
                case "日":
                    weekDays.append("周日");
                    break;
                default:
                    weekDays.append(day);
                    break;
            }
        }
        return "每周" + weekDays;
    }

    /**
     * 计算回款时间
     * @param returnTimeType
     * @param returnTime
     * @param advancesType
     * @param nextTaskTime
     * @return
     */
    public String queryNextTaskTime(Integer returnTimeType, String returnTime, Integer advancesType, String nextTaskTime) {
        if (ObjectUtil.equals(advancesType, 3)) {
            return returnTime;
        }
        if (returnTimeType == null) {
            return "-";
        }

        switch (returnTimeType) {
            case 1:
                return "每日" + returnTime;
            case 2:
                return "每周" + returnTime.replace("_", " ");
            case 3:
                return "每月" + returnTime.replace("_", "日 ");
            case 4:
                if (returnTime.contains("-")) {
                    return returnTime;
                }
                return nextTaskTime + " 每" + returnTime.replace("_", "天的");
            default:
                return "-";
        }
    }
}

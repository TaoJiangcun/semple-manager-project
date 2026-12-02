package com.semple.manager.report.bean.vo;

import com.semple.manager.report.bean.xhs.XhsReportImportSpuCust;
import com.semple.manager.report.bean.xhs.XhsReportImportTotalConsumption;
import com.semple.manager.report.bean.xhs.XhsReportIndustry;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/9/10 16:12
 * @description: 小红书暗点考核计算入参
 */
@Data
public class XhsReportCalculateParamVo {

    /**
     * 单spu单客户（按是否本双月分组，是:true  否:false）
     */
    private Map<Boolean, List<XhsReportImportSpuCust>> spuCustMap;

    /**
     * 总消耗（按是否本双月分组，是:true  否:false）
     */
    private Map<Boolean, List<XhsReportImportTotalConsumption>> totalConsumptionMap;

    /**
     * 获取统计月份对应的存量名单主体
     */
    //private Map<Boolean, List<String>> subjectNameMap;

    /**
     * 存放类别对应的一二级行业信息 例：<1, 出行旅游,旅行社>
     * key：行业分类记录ID {@link XhsReportIndustry#getId()}
     */
    private Map<Long, List<String>> industryMap;

    /**
     * 本双月和上双月数据
     */
    private Map<String, List<String>> monthMap;
}

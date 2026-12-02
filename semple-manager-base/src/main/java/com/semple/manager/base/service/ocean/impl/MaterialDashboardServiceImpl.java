package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.MaterialDashboardService;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.vo.req.ocean.QueryMaterialDashboardFeishuReqVo;
import com.semple.manager.base.vo.resp.ocean.MaterialDashboardAdvertiserAcctInfoRespVo;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @ClassName MaterialDashboardServiceImpl
 * @Author feilong
 * @Date 2026/4/23 18:21
 * @Description
 */
@Slf4j
@Service
public class MaterialDashboardServiceImpl implements MaterialDashboardService {
    @Autowired
    private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SystemTagInfoMapper systemTagInfoMapper;
    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;
    @Autowired
    private OceanConsumeHistoryMapper oceanConsumeHistoryMapper;
    @Autowired
    private AdvertiserAcctRebateInfoMapper advertiserAcctRebateInfoMapper;

    @Override
    public Map<String, Object> tableMeta() {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("code", 0);
        resultMap.put("msg", "");
        Map<String, Object> data = new HashMap<>();
        data.put("tableName", "material_dashboard");
        List<Map<String, Object>> fields = new ArrayList<>();
        Map<String, Object> field = new HashMap<>();
        field.put("fieldID", "advertiser_id");
        field.put("fieldName", "广告账户Id");
        field.put("isPrimary", true);
        field.put("fieldType", 1);
        fields.add(field);
        Map<String, Object> field2 = new HashMap<>();
        field2.put("fieldID", "advertiser_subject");
        field2.put("fieldName", "广告账户主体名称");
        field2.put("isPrimary", false);
        field2.put("fieldType", 1);
        fields.add(field2);
        Map<String, Object> field3 = new HashMap<>();
        field3.put("fieldID", "cust_name");
        field3.put("fieldName", "所属客户");
        field3.put("isPrimary", false);
        field3.put("fieldType", 1);
        fields.add(field3);
        Map<String, Object> field4 = new HashMap<>();
        field4.put("fieldID", "business_name");
        field4.put("fieldName", "商务");
        field4.put("isPrimary", false);
        field4.put("fieldType", 1);
        fields.add(field4);
        Map<String, Object> field5 = new HashMap<>();
        field5.put("fieldID", "medium_name");
        field5.put("fieldName", "媒介");
        field5.put("isPrimary", false);
        field5.put("fieldType", 1);
        fields.add(field5);
        Map<String, Object> field6 = new HashMap<>();
        field6.put("fieldID", "sum_no_grant_cost");
        field6.put("fieldName", "累计消耗");
        field6.put("isPrimary", false);
        field6.put("fieldType", 1);
        fields.add(field6);
        Map<String, Object> field7 = new HashMap<>();
        field7.put("fieldID", "acct_type_name");
        field7.put("fieldName", "账户分类");
        field7.put("isPrimary", false);
        field7.put("fieldType", 1);
        fields.add(field7);
        Map<String, Object> field8 = new HashMap<>();
        field8.put("fieldID", "system_tag_name");
        field8.put("fieldName", "系统标签");
        field8.put("isPrimary", false);
        field8.put("fieldType", 1);
        fields.add(field8);
        Map<String, Object> field9 = new HashMap<>();
        field9.put("fieldID", "cumulative_advance");
        field9.put("fieldName", "累计垫款");
        field9.put("isPrimary", false);
        field9.put("fieldType", 1);
        fields.add(field9);
        data.put("fields", fields);
        resultMap.put("data", data);
        return resultMap;
    }

    @Override
    public Map<String, Object> pageAll(QueryMaterialDashboardFeishuReqVo reqVo) {
        log.info("查询素材看板如参数:{}", reqVo);
//         解析分页参数
        JSONObject paramJson = new JSONObject(reqVo.getParams());
        int pageNum = paramJson.optInt("pageToken",1);
        int pageSize = 50;
        JSONObject dataConfig = new JSONObject(paramJson.getString("datasourceConfig"));
        // 解析日期参数
        // 分页获取公司下,所有以及代理商的账户信息
        Page<MaterialDashboardAdvertiserAcctInfoRespVo> materialDashboardAdvertiserAcctInfoRespVoPage = advertiserAcctInfoMapper.queryAdvertiserByCorporateIdAndAgentType(new Page<>(pageNum, pageSize),dataConfig.getLong("corporateId"), 1L);
        if (CollectionUtils.isEmpty(materialDashboardAdvertiserAcctInfoRespVoPage.getRecords())){
            return Collections.emptyMap();
        }
        log.info("总记录数量:{}", materialDashboardAdvertiserAcctInfoRespVoPage.getTotal());
        // 同时获取商务,媒介的id 并去重
        List<String> userIds = materialDashboardAdvertiserAcctInfoRespVoPage.getRecords().stream()
                .flatMap(record -> Stream.of(record.getBusinessId(), record.getMediumId()))
                .filter(id -> id != null && !id.isEmpty())
                .distinct()
                .collect(Collectors.toList());
        //  获取用户id
        Map<String, String> userMap;
        if (!CollectionUtils.isEmpty(userIds)){
            List<SysUser> sysUsers = sysUserMapper.selectBatchIds(userIds);
            userMap = sysUsers.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName, (k1, k2) -> k1));
        } else {
            userMap = new HashMap<>();
        }
        // 获取系统标签
        List<Long> systemTagIds = materialDashboardAdvertiserAcctInfoRespVoPage.getRecords().stream().map(MaterialDashboardAdvertiserAcctInfoRespVo::getSystemTagId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> systemTageInfoMap = systemTagInfoMapper.selectBatchIds(systemTagIds).stream().collect(Collectors.toMap(SystemTagInfo::getId, SystemTagInfo::getSystemTagName));
        // 获取账户分类
        List<Long> acctTypeIds = materialDashboardAdvertiserAcctInfoRespVoPage.getRecords().stream().map(MaterialDashboardAdvertiserAcctInfoRespVo::getAcctTypeId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> acctTypeInfoMap = acctTypeInfoMapper.selectBatchIds(acctTypeIds).stream().collect(Collectors.toMap(AcctTypeInfo::getId, AcctTypeInfo::getAcctTypeName));
        // 返回值
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("code", 0);
        resultMap.put("msg", "");
        Map<String, Object> data = new HashMap<>();
        data.put("hasMore", materialDashboardAdvertiserAcctInfoRespVoPage.hasNext());
        if (materialDashboardAdvertiserAcctInfoRespVoPage.hasNext()){
            data.put("nextPageToken", String.valueOf(pageNum+1));
        }
        List<Map<String, Object>> records = new ArrayList<>();
        // 遍历广告账户列表
        materialDashboardAdvertiserAcctInfoRespVoPage.getRecords().forEach(record -> {
            Map<String, Object> recordMap = new HashMap<>();
            recordMap.put("primaryID", record.getId().toString());
            Map<String, Object> recordData = new HashMap<>();
            recordData.put("advertiser_id", record.getAdvertiserId().toString());
            recordData.put("advertiser_subject", record.getAdvertiserSubject());
            recordData.put("cust_name", record.getCustName());
            recordData.put("business_name", userMap.getOrDefault(record.getBusinessId(), ""));
            recordData.put("medium_name", userMap.getOrDefault(record.getMediumId(),""));
            recordData.put("system_tag_name", systemTageInfoMap.getOrDefault(record.getSystemTagId(),""));
            recordData.put("acct_type_name", acctTypeInfoMap.getOrDefault(record.getAcctTypeId(),""));
            // 获取广广告账户指定时间/季度的每天的消耗
            List<OceanConsumeHistory> oceanConsumeHistories = oceanConsumeHistoryMapper.queryByAdvertiserIdAndCorporateIdAndAgentIdAndCorporateIdAndDate(
                    dataConfig.optInt("dateType"), dataConfig.optInt("year"), dataConfig.optInt("quarter"),
                    dataConfig.optString("startDate", ""), dataConfig.optString("endDate", ""),
                    record.getAdvertiserId(), record.getCorporateId(), record.getAgentId());
            Map<String, BigDecimal> notGrantCostMap = new HashMap<>();
            if (!CollectionUtils.isEmpty(oceanConsumeHistories)){
                notGrantCostMap = oceanConsumeHistories.stream().collect(Collectors.toMap(OceanConsumeHistory::getDateStr,  history -> history.getNotGrantCost() != null ? history.getNotGrantCost() : BigDecimal.ZERO));
            }
            // 获取时间范围
            LocalDate startDate = null;
            LocalDate endDate = null;
            if (dataConfig.getInt("dateType") == 1){
                // 获取指定年季度的时间范围
                startDate = LocalDate.of(dataConfig.getInt("year"), dataConfig.getInt("quarter") * 3 - 2, 1);
                endDate = startDate.plusMonths(3).minusDays(1);
            } else {
                startDate = LocalDate.parse(dataConfig.optString("startDate"));
                endDate = LocalDate.parse(dataConfig.optString("endDate"));
            }
            // 获取广告账户指定时间类每天的返点
            List<AdvertiserAcctRebateInfo> advertiserAcctRebateInfos = advertiserAcctRebateInfoMapper.queryHistoryRebateInfoByCorporateIdAndAgentIdAndAdvertiserId(dataConfig.optInt("dateType"), dataConfig.optInt("year"), dataConfig.optInt("quarter"),
                    dataConfig.optString("startDate", ""), dataConfig.optString("endDate", ""),
                    record.getCustId(), record.getAdvertiserId(), record.getAgentId());
            // 遍历计算每日返点
            Map<String, RebateDatePolicy> rebateMap =  calculateDailyRebate(startDate, endDate, advertiserAcctRebateInfos);
            // 计算每日累计垫款
            LocalDate currentDate = startDate;
            BigDecimal sumNotGrantCost = BigDecimal.ZERO;
            BigDecimal cumulativeAdvance = BigDecimal.ZERO;
            while (!currentDate.isAfter(endDate)) {
                // 获取当天的消耗
                BigDecimal notGrantCost = notGrantCostMap.getOrDefault(currentDate.toString(), BigDecimal.ZERO);
                sumNotGrantCost = sumNotGrantCost.add(notGrantCost);
                // 获取当天的返点
                RebateDatePolicy rebateDatePolicy = rebateMap.getOrDefault(currentDate.toString(), new RebateDatePolicy(0L, BigDecimal.ZERO));
                BigDecimal currentAdvance;
                if (rebateDatePolicy.getRebateTypeId() == 1 || rebateDatePolicy.getRebateTypeId() == 2|| rebateDatePolicy.getRebateTypeId() == 0){
                    // 消耗 - (当日消耗/当日政)
                    currentAdvance = notGrantCost.subtract(notGrantCost.multiply(rebateDatePolicy.getRebate())).setScale(2, RoundingMode.HALF_EVEN);
                } else {
                   // 当日消耗*服务费比例
                    currentAdvance = notGrantCost.multiply(rebateDatePolicy.getRebate()).setScale(2, RoundingMode.HALF_EVEN);
                }
                cumulativeAdvance = cumulativeAdvance.add(currentAdvance);
                currentDate = currentDate.plusDays(1);
            }
            recordData.put("sum_no_grant_cost", sumNotGrantCost.toString());
            recordData.put("cumulative_advance", cumulativeAdvance.toString());
            recordMap.put("data", recordData);
            records.add(recordMap);
        });
        data.put("records", records);
        resultMap.put("data", data);
        return resultMap;
    }


    /**
     * 计算时间范围内每日的返点
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param rebateInfos 返点信息列表
     * @return 每日返点Map，key为日期字符串(yyyy-MM-dd)，value为返点值
     */
    private Map<String, RebateDatePolicy> calculateDailyRebate(LocalDate startDate, LocalDate endDate, List<AdvertiserAcctRebateInfo> rebateInfos) {
        Map<String, RebateDatePolicy> rebateMap = new HashMap<>();

        if (CollectionUtils.isEmpty(rebateInfos) || startDate == null || endDate == null) {
            return rebateMap;
        }
        // 预先转换返点记录的日期，避免重复计算，并过滤掉无效数据
        List<RebateDateRange> validRebates = rebateInfos.stream()
                .filter(rebate -> rebate.getCreateTime() != null)
                .map(rebate -> {
                    LocalDate createTime = rebate.getCreateTime().toInstant()
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate();
                    LocalDate endTime = rebate.getEndTime() != null ?
                            rebate.getEndTime().toInstant()
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate() : null;
                    return new RebateDateRange(rebate, createTime, endTime);
                })
                .collect(Collectors.toList());
        // 遍历每一天
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            String dateStr = currentDate.toString();

            // 找到当前日期有效的返点记录
            LocalDate finalCurrentDate = currentDate;
            AdvertiserAcctRebateInfo validRebate = validRebates.stream()
                    .filter(rebateRange -> {
                        // 返点在当天有效：create_time <= 当前日期 <= end_time（或end_time为空）
                        return !finalCurrentDate.isBefore(rebateRange.createTime) &&
                                (rebateRange.endTime == null || !finalCurrentDate.isAfter(rebateRange.endTime));
                    })
                    .map(rebateRange -> rebateRange.rebate)
                    .reduce((first, second) -> second)
                    .orElse(null);

            // 计算当天的返点值
            if (validRebate != null) {
                rebateMap.put(dateStr, new RebateDatePolicy(validRebate.getRebateTypeId(), calculateRebateValue(validRebate)));
            } else {
                rebateMap.put(dateStr, new RebateDatePolicy(0L, BigDecimal.ZERO));
            }
            currentDate = currentDate.plusDays(1);
        }
        return rebateMap;
    }

    private static  class RebateDatePolicy {
        private  Long  rebateTypeId;
        private BigDecimal rebate;

        RebateDatePolicy(Long  rebateTypeId, BigDecimal rebate) {
            this.rebate = rebate;
            this.rebateTypeId = rebateTypeId;
        }
        public Long getRebateTypeId() {
            return rebateTypeId;
        }
        public BigDecimal getRebate() {
            return rebate;
        }
    }


    /**
     * 内部类：用于存储返点及其日期范围
     */
    private static class RebateDateRange {
        AdvertiserAcctRebateInfo rebate;
        LocalDate createTime;
        LocalDate endTime;

        RebateDateRange(AdvertiserAcctRebateInfo rebate, LocalDate createTime, LocalDate endTime) {
            this.rebate = rebate;
            this.createTime = createTime;
            this.endTime = endTime;
        }
    }

    /**
     * 计算单个返点记录的返点值
     * @param rebate 返点信息
     * @return 返点值
     */
    private BigDecimal calculateRebateValue(AdvertiserAcctRebateInfo rebate) {
        if (rebate == null) {
            return BigDecimal.ZERO;
        }

        Long rebateTypeId = rebate.getRebateTypeId();

        // 返点类型 1或2：货点/现金点返点
        if (rebateTypeId != null && (rebateTypeId == 1 || rebateTypeId == 2)) {
            // 优先使用对公返点
            if ((rebate.getPublicPolicy() != null && rebate.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0)||
                rebate.getPublicAfter() != null && rebate.getPublicAfter().compareTo(BigDecimal.ZERO) > 0) {
                return rebate.getRebateTypeId()==1?ReturnPointUtil.getPostReturnPolicy("返点-现金点",rebate.getPublicAfter().add(rebate.getPublicPolicy())):ReturnPointUtil.getPostReturnPolicy("返点-货点",rebate.getPublicAfter().add(rebate.getPublicPolicy()));
            } else  {
                return rebate.getRebateTypeId()==1?ReturnPointUtil.getPostReturnPolicy("返点-现金点",rebate.getPrivatePolicy().add(rebate.getPrivateAfter())).subtract(BigDecimal.valueOf(0.025)):ReturnPointUtil.getPostReturnPolicy("返点-货点",rebate.getPrivatePolicy().add(rebate.getPrivateAfter())).subtract(BigDecimal.valueOf(0.025));
            }
        }
        // 返点类型 3或4：服务费返点
        else if (rebateTypeId != null && (rebateTypeId == 3 || rebateTypeId == 4)) {
            // 服务费返点计算逻辑（根据实际业务需求调整）
            if (rebate.getPublicPolicy() != null && rebate.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0) {
                return rebate.getPublicPolicy();
            }
        }

        return BigDecimal.ZERO;
    }
}

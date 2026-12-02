package com.semple.manager.hotmaterialderive.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiser;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserCost;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserMaterial;
import com.semple.manager.hotmaterialderive.bean.HotMaterialUploadVideoCost;
import com.semple.manager.hotmaterialderive.bean.vo.AdvReportDataVo;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialAdvertiserCostMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialAdvertiserMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialUploadVideoCostMapper;
import com.semple.manager.hotmaterialderive.req.vo.QueryMaterialReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.QueryAllMaterialRespVo;
import com.semple.manager.hotmaterialderive.resp.vo.QueryMaterialRespVo;
import com.semple.manager.hotmaterialderive.service.HotMaterialAdvertiserCostService;
import com.semple.manager.hotmaterialderive.service.OceanAdService;
import com.semple.manager.hotmaterialderive.service.OceanMaterialService;
import com.semple.manager.hotmaterialderive.service.OceanQianchuanService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
@Slf4j
public class HotMaterialAdvertiserCostServiceImpl implements HotMaterialAdvertiserCostService {


    @Autowired
    private HotMaterialAdvertiserMapper hotMaterialAdvertiserMapper;


    @Autowired
    private HotMaterialAdvertiserCostMapper hotMaterialAdvertiserCostMapper;


    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private OceanAdService oceanAdService;


    @Autowired
    private OceanQianchuanService oceanQianchuanService;


    @Autowired
    private OceanMaterialService oceanMaterialService;


    @Autowired
    private HotMaterialUploadVideoCostMapper hotMaterialUploadVideoCostMapper;



    private static final String TABLE_NAME = "hot_material_advertiser_cost";


    @Override
    public void synAdAdvertiserCost(Long corporateId) {
        log.info("开始同步ad账户消耗开始");
        String startTime = DateUtils.getThirftyDay(DateUtils.DATE_FORMAT).concat(" 00:00:00");
        String endTime = DateUtils.getYesterDay(DateUtils.DATE_FORMAT).concat(" 23:59:59");
        List<HotMaterialAdvertiser> advertiserList = hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>().eq(HotMaterialAdvertiser::getDeleted, 1)
                .eq(HotMaterialAdvertiser::getCorporateId, corporateId).eq(HotMaterialAdvertiser::getAcctType, "ad"));
        if (!CollectionUtil.isEmpty(advertiserList)) {
            for (HotMaterialAdvertiser advertiser : advertiserList) {
                try {
                    List<HotMaterialAdvertiserCost> reportDateList = new ArrayList<>();
                    oceanAdService.getReport(advertiser.getAgentId(), Long.parseLong(advertiser.getAdvertiserId()), 1, 1, startTime, endTime, reportDateList);
                    List<HotMaterialAdvertiserCost> insertList = new ArrayList<>();
                    for (int i = 0; i < reportDateList.size(); i++) {
                        if ((i + 1) % 1000 == 0) {
                            insertList.add(reportDateList.get(i));
                            hotMaterialAdvertiserCostMapper.batchInsert(insertList,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                            insertList.clear();
                        } else {
                            insertList.add(reportDateList.get(i));
                        }
                    }
                    if (!CollectionUtils.isEmpty(insertList)) {
                        hotMaterialAdvertiserCostMapper.batchInsert(insertList,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                        insertList.clear();
                    }
                } catch (Exception e) {
                    log.error("获取账户消耗异常：{}", e);
                    continue;
                }
            }
        }
        log.info("开始同步ad账户消耗结束");
    }


    @Override
    public void synQianchuanAdvertiserCost(Long corporateId) {
        log.info("开始同步千川账户消耗开始");
        String startTime = DateUtils.getThirftyDay(DateUtils.DATE_FORMAT).concat(" 00:00:00");
        String endTime = DateUtils.getYesterDay(DateUtils.DATE_FORMAT).concat(" 23:59:59");
        List<HotMaterialAdvertiser> advertiserList = hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>().eq(HotMaterialAdvertiser::getDeleted, 1)
                .eq(HotMaterialAdvertiser::getCorporateId, corporateId).eq(HotMaterialAdvertiser::getAcctType, "qianchuan"));
        if (CollectionUtil.isEmpty(advertiserList)) {
            log.info("无千川广告主数据，跳过同步");
            return;
        }

        // 拆分列表为两部分
        int mid = advertiserList.size() / 2;
        List<HotMaterialAdvertiser> part1 = advertiserList.subList(0, mid);
        List<HotMaterialAdvertiser> part2 = advertiserList.subList(mid, advertiserList.size());

        // 创建固定大小线程池
        ExecutorService executor = Executors.newFixedThreadPool(2);
        // 提交两个任务
        CompletableFuture<Void> future1 = CompletableFuture.runAsync(() -> processAdvertisers(part1, startTime, endTime,corporateId), executor);
        CompletableFuture<Void> future2 = CompletableFuture.runAsync(() -> processAdvertisers(part2, startTime, endTime,corporateId), executor);

        // 等待两个任务完成
        CompletableFuture.allOf(future1, future2).join();

        executor.shutdown();
        log.info("千川账户消耗同步全部完成！");
    }


    private void processAdvertisers(List<HotMaterialAdvertiser> advertisers, String startTime, String endTime,Long corporateId) {
        for (HotMaterialAdvertiser advertiser : advertisers) {
            try {
                List<HotMaterialAdvertiserCost> reportDataList = new ArrayList<>();
                oceanQianchuanService.getMaterialReport(
                        advertiser.getAgentId(),
                        DateUtils.getThirftyDay(DateUtils.DATE_FORMAT),
                        DateUtils.getYesterDay(DateUtils.DATE_FORMAT),
                        Long.parseLong(advertiser.getAdvertiserId()),
                        reportDataList, 1, 1
                );

                // 获取全域数据
                List<Long> awemeIds = new ArrayList<>();
                Map<String, Object> livefilterMap = new HashMap<>();
                livefilterMap.put("marketing_goal", "LIVE_PROM_GOODS");
                oceanQianchuanService.getUniAwemeAuthorize(
                        advertiser.getAgentId(),
                        Long.parseLong(advertiser.getAdvertiserId()),
                        livefilterMap,
                        awemeIds, 1, 1
                );

                List<HotMaterialAdvertiserCost> uniReportDataList = new ArrayList<>();
                for (Long awemeId : awemeIds) {
                    // 控成本投放
                    List<Map<String, Object>> filterMapList = buildFilterMaps(awemeId, "0");
                    oceanQianchuanService.getUniPromotionReport(
                            advertiser.getAgentId(), startTime, endTime,
                            Long.parseLong(advertiser.getAdvertiserId()),
                            filterMapList, uniReportDataList, 1, 1
                    );

                    // 放量投放
                    List<Map<String, Object>> flFilterMapList = buildFilterMaps(awemeId, "7");
                    oceanQianchuanService.getUniPromotionReport(
                            advertiser.getAgentId(), startTime, endTime,
                            Long.parseLong(advertiser.getAdvertiserId()),
                            flFilterMapList, uniReportDataList, 1, 1
                    );
                }

                // 合并 material 维度数据
                Map<String, HotMaterialAdvertiserCost> uniReportDataMap = reportDataList.stream()
                        .collect(Collectors.toMap(
                                item -> item.getAdvertiserId() + "_" + item.getMaterialId(),
                                item -> item,
                                (oldVal, newVal) -> newVal
                        ));

                for (HotMaterialAdvertiserCost uniReportData : uniReportDataList) {
                    String key = uniReportData.getAdvertiserId() + "_" + uniReportData.getMaterialId();
                    if (uniReportDataMap.containsKey(key)) {
                        HotMaterialAdvertiserCost old = uniReportDataMap.get(key);
                        mergeCostData(uniReportData, old);
                    }
                    reportDataList.add(uniReportData);
                }

                // 合并商品维度数据
                Map<String, HotMaterialAdvertiserCost> uniProductReportDataMap = reportDataList.stream()
                        .collect(Collectors.toMap(
                                item -> item.getAdvertiserId() + "_" + item.getMaterialId(),
                                item -> item,
                                (oldVal, newVal) -> newVal
                        ));

                List<HotMaterialAdvertiserCost> uniProductReportDataList = new ArrayList<>();
                oceanQianchuanService.getProductUniPromotionReport(
                        advertiser.getAgentId(), startTime, endTime,
                        Long.parseLong(advertiser.getAdvertiserId()),
                        uniProductReportDataList, 1, 1
                );

                for (HotMaterialAdvertiserCost uniReportData : uniProductReportDataList) {
                    String key = uniReportData.getAdvertiserId() + "_" + uniReportData.getMaterialId();
                    if (uniProductReportDataMap.containsKey(key)) {
                        HotMaterialAdvertiserCost old = uniProductReportDataMap.get(key);
                        mergeCostData(uniReportData, old);
                    }
                    reportDataList.add(uniReportData);
                }

                // 批量插入
                List<HotMaterialAdvertiserCost> insertList = new ArrayList<>();
                for (int i = 0; i < reportDataList.size(); i++) {
                    insertList.add(reportDataList.get(i));
                    if ((i + 1) % 1000 == 0 || i == reportDataList.size() - 1) {
                        hotMaterialAdvertiserCostMapper.batchInsert(insertList,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                        insertList.clear();
                    }
                }

                log.info("广告主 {} 消耗数据同步成功！", advertiser.getAdvertiserId());
            } catch (Exception e) {
                log.error("处理广告主 {} 时出错,{}", advertiser.getAdvertiserId(), ExceptionUtils.getStackTrace(e));
                // continue 下一个
            }
        }
    }


    // 抽取 filter 构建逻辑
    private List<Map<String, Object>> buildFilterMaps(Long awemeId, String smartBidType) {
        List<Map<String, Object>> list = new ArrayList<>();

        // anchor_id filter
        Map<String, Object> anchorFilter = new HashMap<>();
        anchorFilter.put("field", "anchor_id");
        anchorFilter.put("operator", 7);
        anchorFilter.put("values", Collections.singletonList(String.valueOf(awemeId)));
        list.add(anchorFilter);

        // smart bid type filter
        Map<String, Object> bidFilter = new HashMap<>();
        bidFilter.put("field", "aggregate_smart_bid_type");
        bidFilter.put("operator", 7);
        bidFilter.put("values", Collections.singletonList(smartBidType));
        list.add(bidFilter);

        // ecp_app_id filter
        Map<String, Object> ecpFilter = new HashMap<>();
        ecpFilter.put("field", "ecp_app_id");
        ecpFilter.put("operator", 7);
        ecpFilter.put("values", Collections.singletonList("1"));
        list.add(ecpFilter);
        return list;
    }


    private void mergeCostData(HotMaterialAdvertiserCost target, HotMaterialAdvertiserCost source) {
        target.setClickCnt(target.getClickCnt() + source.getClickCnt());
        target.setStatCost(target.getStatCost().add(source.getStatCost()));
        target.setAttributionConversionRate(target.getAttributionConversionRate().add(source.getAttributionConversionRate()));
        target.setCtr(target.getCtr().add(source.getCtr()));
        target.setRoi(target.getRoi().add(source.getRoi()));
    }


    @Override
    public void synAdAdvertiserMaterialData(Long corporateId) {
        List<HotMaterialAdvertiser> list = hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>()
                .eq(HotMaterialAdvertiser::getCorporateId, corporateId).eq(HotMaterialAdvertiser::getAcctType, "ad"));
        if (!CollectionUtils.isEmpty(list)) {
            for (HotMaterialAdvertiser advertiser : list) {
                List<String> accessTokens = redisUtils.scan(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advertiser.getAgentId(), "*"), -1);
                if (CollectionUtils.isEmpty(accessTokens)) {
                    log.error("获取到token为空，{}", JsonUtils.toJson(advertiser));
                    continue;
                }
                try {
                    List<Long> materialIds = hotMaterialAdvertiserCostMapper.queryAdvMaterials(advertiser.getAdvertiserId(),TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                    if (!CollectionUtils.isEmpty(materialIds)) {
                        List<HotMaterialAdvertiserCost> hotMaterialAdvertiserCosts = new ArrayList<>();
                        List<Long> mid = new ArrayList<>();
                        for (int i = 0; i < materialIds.size(); i++) {
                            if ((i + 1) % 100 == 0) {
                                mid.add(materialIds.get(i));
                                oceanAdService.getAdvMaterialDetail(advertiser.getAgentId(), Long.parseLong(advertiser.getAdvertiserId()), mid, hotMaterialAdvertiserCosts, 1, 1);
                                mid.clear();
                            } else {
                                mid.add(materialIds.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(mid)) {
                            oceanAdService.getAdvMaterialDetail(advertiser.getAgentId(), Long.parseLong(advertiser.getAdvertiserId()), mid, hotMaterialAdvertiserCosts, 1, 1);
                            mid.clear();
                        }
                        List<HotMaterialAdvertiserCost> updateList = new ArrayList<>();
                        for (int i = 0; i < hotMaterialAdvertiserCosts.size(); i++) {
                            if ((i + 1) % 500 == 0) {
                                updateList.add(hotMaterialAdvertiserCosts.get(i));
                                hotMaterialAdvertiserCostMapper.batchUpdate(updateList,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                                updateList.clear();
                            } else {
                                updateList.add(hotMaterialAdvertiserCosts.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(updateList)) {
                            hotMaterialAdvertiserCostMapper.batchUpdate(updateList,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                            updateList.clear();
                        }
                    }
                } catch (Exception e) {
                    log.error("同步ad素材数据失败！", e);
                    continue;
                }
            }
        }
    }


    @Override
    public void synUploadAdAdvertiserCost(Long corporateId) {
        List<HotMaterialUploadVideoCost> list = hotMaterialUploadVideoCostMapper.selectList(new LambdaQueryWrapper<HotMaterialUploadVideoCost>()
                .eq(HotMaterialUploadVideoCost::getCorporateId, corporateId).eq(HotMaterialUploadVideoCost::getAcctType, "ad"));
        Map<String, List<HotMaterialUploadVideoCost>> resultMap = list.stream()
                .collect(Collectors.groupingBy(HotMaterialUploadVideoCost::getAdvertiserId));
        String startTime = DateUtils.getThirftyDay(DateUtils.DATE_FORMAT).concat(" 00:00:00");
        String endTime = DateUtils.getYesterDay(DateUtils.DATE_FORMAT).concat(" 23:59:59");
        List<HotMaterialUploadVideoCost> reportDateList = new ArrayList<>();
        for (Map.Entry<String, List<HotMaterialUploadVideoCost>> entry : resultMap.entrySet()) {
            String advertiserId = entry.getKey();
            List<HotMaterialUploadVideoCost> uploadVideoCostList = entry.getValue();
            List<String> materialIds = CollectionUtils.isEmpty(uploadVideoCostList) ? Collections.EMPTY_LIST : uploadVideoCostList.stream().map(HotMaterialUploadVideoCost::getMaterialId).collect(Collectors.toList());
            List<Map<String, Object>> filtersMap = new ArrayList<>();
            for (String materialId : materialIds) {
                Map<String, Object> map = new HashMap<>();
                map.put("field", "material_id");
                map.put("operator", 1);
                map.put("type", 2);

                List<String> values = new ArrayList<>();
                values.add(materialId);
                map.put("values", values);
                filtersMap.add(map);
            }

            // 过滤条件
            Map<String, Object> filterMap = new HashMap<>();
            filterMap.put("field", "stat_cost");
            filterMap.put("type", 3);
            filterMap.put("operator", 5);
            List<String> values = new ArrayList<>();
            values.add("0");
            filterMap.put("values", values);
            filtersMap.add(filterMap);
            oceanAdService.getUploadReport(uploadVideoCostList.get(0).getAgentId(), Long.parseLong(advertiserId), 1, 1, startTime, endTime, reportDateList, filtersMap);
        }
        log.info("上传视频素材数据获取完成！{}", JsonUtils.toJson(reportDateList));
        List<HotMaterialUploadVideoCost> updateList = new ArrayList<>();
        for (int i = 0; i < reportDateList.size(); i++) {
            if ((i + 1) % 500 == 0) {
                updateList.add(reportDateList.get(i));
                hotMaterialUploadVideoCostMapper.batchUpdate(updateList);
                updateList.clear();
            } else {
                updateList.add(reportDateList.get(i));
            }
        }
        if (!CollectionUtils.isEmpty(updateList)) {
            hotMaterialUploadVideoCostMapper.batchUpdate(updateList);
            updateList.clear();
        }
    }

    @Override
    public void synUploadQianchuanAdvertiserCost(Long corporateId) {
        List<HotMaterialUploadVideoCost> list = hotMaterialUploadVideoCostMapper.selectList(new LambdaQueryWrapper<HotMaterialUploadVideoCost>()
                .eq(HotMaterialUploadVideoCost::getCorporateId, corporateId).eq(HotMaterialUploadVideoCost::getAcctType, "qianchuan"));
        Map<String, List<HotMaterialUploadVideoCost>> resultMap = list.stream()
                .collect(Collectors.groupingBy(HotMaterialUploadVideoCost::getAdvertiserId));
        String startTime = DateUtils.getThirftyDay(DateUtils.DATE_FORMAT).concat(" 00:00:00");
        String endTime = DateUtils.getYesterDay(DateUtils.DATE_FORMAT).concat(" 23:59:59");
        List<HotMaterialUploadVideoCost> reportDateList = new ArrayList<>();
        for (Map.Entry<String, List<HotMaterialUploadVideoCost>> entry : resultMap.entrySet()) {
            String advertiserId = entry.getKey();
            List<HotMaterialUploadVideoCost> uploadVideoCostList = entry.getValue();
            List<String> materialIds = CollectionUtils.isEmpty(uploadVideoCostList) ? Collections.EMPTY_LIST : uploadVideoCostList.stream().map(HotMaterialUploadVideoCost::getMaterialId).distinct().collect(Collectors.toList());
            List<Long> materialIdList = CollectionUtils.isEmpty(materialIds) ? Collections.EMPTY_LIST : materialIds.stream().map(Long::parseLong).collect(Collectors.toList());
            List<HotMaterialUploadVideoCost> reportDataList = new ArrayList<>();
            oceanQianchuanService.getUploadMaterialReport(uploadVideoCostList.get(0).getAgentId(), DateUtils.getThirftyDay(DateUtils.DATE_FORMAT), DateUtils.getYesterDay(DateUtils.DATE_FORMAT), Long.parseLong(advertiserId), materialIdList, reportDataList, 1, 1);

            List<HotMaterialUploadVideoCost> updateList = new ArrayList<>();
            for (int i = 0; i < reportDataList.size(); i++) {
                if ((i + 1) % 500 == 0) {
                    updateList.add(reportDateList.get(i));
                    hotMaterialUploadVideoCostMapper.batchUpdate(updateList);
                    updateList.clear();
                } else {
                    updateList.add(reportDataList.get(i));
                }
            }
            if (!CollectionUtils.isEmpty(updateList)) {
                hotMaterialUploadVideoCostMapper.batchUpdate(updateList);
                updateList.clear();
            }


            //获取全域数据
            List<Long> awemeIds = new ArrayList<>();
            Map<String, Object> livefilterMap = new HashMap<>();
            livefilterMap.put("marketing_goal", "LIVE_PROM_GOODS");
            oceanQianchuanService.getUniAwemeAuthorize(uploadVideoCostList.get(0).getAgentId(), Long.parseLong(advertiserId), livefilterMap, awemeIds, 1, 1);

            List<HotMaterialUploadVideoCost> uniReportDataList = new ArrayList<>();

            Map<String, Object> materialFilterMap = new HashMap<>();
            materialFilterMap.put("field", "material_id");
            materialFilterMap.put("operator", 7);
            List<String> materialValues = new ArrayList<>();
            for (String mid : materialIds) {
                materialValues.add(mid);
            }
            materialFilterMap.put("values", materialValues);
            for (Long awemeId : awemeIds) {
                List<Map<String, Object>> filterMapList = new ArrayList<>();
                Map<String, Object> filterMap = new HashMap<>();
                filterMap.put("field", "anchor_id");
                filterMap.put("operator", 7);
                List<String> values = new ArrayList<>();
                values.add(String.valueOf(awemeId));
                filterMap.put("values", values);

                //控成本投放
                Map<String, Object> aggregateMap = new HashMap<>();
                aggregateMap.put("field", "aggregate_smart_bid_type");
                aggregateMap.put("operator", 7);
                List<String> aggregateValues = new ArrayList<>();
                aggregateValues.add("0");
                aggregateMap.put("values", aggregateValues);

                Map<String, Object> ecpfilterMap = new HashMap<>();
                ecpfilterMap.put("field", "ecp_app_id");
                ecpfilterMap.put("operator", 7);
                List<String> ecpValues = new ArrayList<>();
                ecpValues.add("1");
                ecpfilterMap.put("values", ecpValues);

                filterMapList.add(filterMap);
                filterMapList.add(aggregateMap);
                filterMapList.add(ecpfilterMap);
                filterMapList.add(materialFilterMap);
                oceanQianchuanService.getUploadUniPromotionReport(uploadVideoCostList.get(0).getAgentId(), startTime, endTime, Long.parseLong(advertiserId), filterMapList, uniReportDataList, 1, 1);

                //放量投放
                List<Map<String, Object>> flFilterMapList = new ArrayList<>();
                Map<String, Object> flAggregateMap = new HashMap<>();
                flAggregateMap.put("field", "aggregate_smart_bid_type");
                flAggregateMap.put("operator", 7);
                List<String> flAggregateValues = new ArrayList<>();
                flAggregateValues.add("7");
                flAggregateMap.put("values", flAggregateValues);
                flFilterMapList.add(filterMap);
                flFilterMapList.add(flAggregateMap);
                flFilterMapList.add(ecpfilterMap);
                flFilterMapList.add(materialFilterMap);
                oceanQianchuanService.getUploadUniPromotionReport(uploadVideoCostList.get(0).getAgentId(), startTime, endTime, Long.parseLong(advertiserId), flFilterMapList, uniReportDataList, 1, 1);
            }
            List<HotMaterialUploadVideoCost> updateUniPromotionReportList = new ArrayList<>();
            for (HotMaterialUploadVideoCost uniReportData : uniReportDataList) {
                List<HotMaterialUploadVideoCost> advertiserMaterialList = hotMaterialUploadVideoCostMapper.selectList(new LambdaQueryWrapper<HotMaterialUploadVideoCost>()
                        .eq(HotMaterialUploadVideoCost::getAdvertiserId, uniReportData.getAdvertiserId()).eq(HotMaterialUploadVideoCost::getMaterialId, uniReportData.getMaterialId()));
                HotMaterialUploadVideoCost oldHotMaterialAdvertiserCost = advertiserMaterialList.get(0);
                uniReportData.setStatCost(uniReportData.getStatCost().add(oldHotMaterialAdvertiserCost.getStatCost()));
                uniReportData.setRoi(uniReportData.getRoi().add(oldHotMaterialAdvertiserCost.getRoi()));
                uniReportData.setCost(uniReportData.getCost().add(oldHotMaterialAdvertiserCost.getCost()));
                updateUniPromotionReportList.add(uniReportData);
            }
            log.info("uniReportDataList:{}", JsonUtils.toJson(uniReportDataList));
            List<HotMaterialUploadVideoCost> updateUniList = new ArrayList<>();
            for (int i = 0; i < updateUniPromotionReportList.size(); i++) {
                if ((i + 1) % 500 == 0) {
                    updateUniList.add(updateUniPromotionReportList.get(i));
                    hotMaterialUploadVideoCostMapper.batchUpdate(updateUniList);
                    updateUniList.clear();
                } else {
                    updateUniList.add(updateUniPromotionReportList.get(i));
                }
            }
            if (!CollectionUtils.isEmpty(updateUniList)) {
                hotMaterialUploadVideoCostMapper.batchUpdate(updateUniList);
                updateUniList.clear();
            }
            //获取商品维度的全域数据
            List<HotMaterialUploadVideoCost> uniProductReportDataList = new ArrayList<>();
            List<Map<String, Object>> productfilterMapList = new ArrayList<>();
            productfilterMapList.add(materialFilterMap);
            oceanQianchuanService.getUploadProductUniPromotionReport(uploadVideoCostList.get(0).getAgentId(), startTime, endTime, Long.parseLong(advertiserId), productfilterMapList, uniProductReportDataList, 1, 1);
            List<HotMaterialUploadVideoCost> updateUniProductPromotionReportList = new ArrayList<>();
            for (HotMaterialUploadVideoCost uniReportData : uniProductReportDataList) {
                List<HotMaterialUploadVideoCost> advertiserMaterialList = hotMaterialUploadVideoCostMapper.selectList(new LambdaQueryWrapper<HotMaterialUploadVideoCost>()
                        .eq(HotMaterialUploadVideoCost::getAdvertiserId, uniReportData.getAdvertiserId()).eq(HotMaterialUploadVideoCost::getMaterialId, uniReportData.getMaterialId()));
                HotMaterialUploadVideoCost oldHotMaterialAdvertiserCost = advertiserMaterialList.get(0);
                uniReportData.setStatCost(uniReportData.getStatCost().add(oldHotMaterialAdvertiserCost.getStatCost()));
                uniReportData.setRoi(uniReportData.getRoi().add(oldHotMaterialAdvertiserCost.getRoi()));
                uniReportData.setCost(uniReportData.getCost().add(oldHotMaterialAdvertiserCost.getCost()));
                updateUniProductPromotionReportList.add(uniReportData);
            }
            List<HotMaterialUploadVideoCost> updateUniProductList = new ArrayList<>();
            for (int i = 0; i < updateUniProductPromotionReportList.size(); i++) {
                if ((i + 1) % 500 == 0) {
                    updateUniProductList.add(updateUniProductPromotionReportList.get(i));
                    hotMaterialUploadVideoCostMapper.batchUpdate(updateUniProductList);
                    updateUniProductList.clear();
                } else {
                    updateUniProductList.add(updateUniProductPromotionReportList.get(i));
                }
            }
            if (!CollectionUtils.isEmpty(updateUniProductList)) {
                hotMaterialUploadVideoCostMapper.batchUpdate(updateUniProductList);
                updateUniProductList.clear();
            }
            log.info("同步千川消耗数据成功！");
        }
    }

    @Override
    public void synQianchuanAdvertiserMaterialData(Long corporateId) {
        List<HotMaterialAdvertiser> list = hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>()
                .eq(HotMaterialAdvertiser::getCorporateId, corporateId).eq(HotMaterialAdvertiser::getAcctType, "qianchuan"));
        if (!CollectionUtils.isEmpty(list)) {
            for (HotMaterialAdvertiser advertiser : list) {
                try {
                    List<Long> materialIds = hotMaterialAdvertiserCostMapper.queryAdvMaterials(advertiser.getAdvertiserId(),TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                    if (!CollectionUtils.isEmpty(materialIds)) {
                        List<HotMaterialAdvertiserCost> hotMaterialAdvertiserCosts = new ArrayList<>();
                        List<Long> mid = new ArrayList<>();
                        for (int i = 0; i < materialIds.size(); i++) {
                            if ((i + 1) % 100 == 0) {
                                mid.add(materialIds.get(i));
                                oceanQianchuanService.getAdvMaterialDetail(advertiser.getAgentId(), Long.parseLong(advertiser.getAdvertiserId()), mid, hotMaterialAdvertiserCosts, 1, 1);
                                mid.clear();
                            } else {
                                mid.add(materialIds.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(mid)) {
                            oceanQianchuanService.getAdvMaterialDetail(advertiser.getAgentId(), Long.parseLong(advertiser.getAdvertiserId()), mid, hotMaterialAdvertiserCosts, 1, 1);
                            mid.clear();
                        }
                        List<HotMaterialAdvertiserCost> updateList = new ArrayList<>();
                        for (int i = 0; i < hotMaterialAdvertiserCosts.size(); i++) {
                            if ((i + 1) % 500 == 0) {
                                updateList.add(hotMaterialAdvertiserCosts.get(i));
                                hotMaterialAdvertiserCostMapper.batchUpdate(updateList,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                                updateList.clear();
                            } else {
                                updateList.add(hotMaterialAdvertiserCosts.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(updateList)) {
                            hotMaterialAdvertiserCostMapper.batchUpdate(updateList,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                            updateList.clear();
                        }
                    }
                } catch (Exception e) {
                    log.error("同步千川素材数据失败！", e);
                    continue;
                }
            }
        }
    }

    @Override
    public Page<QueryMaterialRespVo> queryMaterialByCost(QueryMaterialReqVo reqVo, Long corporateId) {
        Page page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        reqVo.setCorporateId(corporateId);
        Page<QueryMaterialRespVo> resultPage = hotMaterialAdvertiserCostMapper.queryMaterialByCost(page, reqVo,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
        return resultPage;
    }

    @Override
    public List<QueryAllMaterialRespVo> queryAllVideo(Long agentId, String advertiserId, Long corporateId) {
        if (agentId != null && StringUtils.isEmpty(advertiserId) && redisUtils.exists(String.format(RedisKeyConstant.HOT_MATERIAL_DERIVE_VIDEO_AGENT_KEY, corporateId, agentId))) {
            return (List<QueryAllMaterialRespVo>) redisUtils.getObj(String.format(RedisKeyConstant.HOT_MATERIAL_DERIVE_VIDEO_AGENT_KEY, corporateId, agentId));
        } else if (agentId != null && !StringUtils.isEmpty(advertiserId) && redisUtils.exists(String.format(RedisKeyConstant.HOT_MATERIAL_DERIVE_VIDEO_AGENT_ADV_KEY, corporateId, agentId, advertiserId))) {
            return (List<QueryAllMaterialRespVo>) redisUtils.getObj(String.format(RedisKeyConstant.HOT_MATERIAL_DERIVE_VIDEO_AGENT_ADV_KEY, corporateId, agentId, advertiserId));
        } else {
            return hotMaterialAdvertiserCostMapper.queryAllVideo(agentId, advertiserId, corporateId,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
        }
    }

    @Override
    public void synAllVideo(Long corporateId) {
        List<Long> agentIds = hotMaterialAdvertiserMapper.queryByGroupByAgentId(corporateId);
        for (Long agentId : agentIds) {
            List<QueryAllMaterialRespVo> queryAgentVideo = hotMaterialAdvertiserCostMapper.queryAllVideo(agentId, null, corporateId,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
            redisUtils.setObjex(String.format(RedisKeyConstant.HOT_MATERIAL_DERIVE_VIDEO_AGENT_KEY, corporateId, agentId), queryAgentVideo, 60 * 60 * 24);
            List<HotMaterialAdvertiser> advList = hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>()
                    .select(HotMaterialAdvertiser::getAdvertiserId).eq(HotMaterialAdvertiser::getAgentId, agentId).eq(HotMaterialAdvertiser::getCorporateId, corporateId));
            for (HotMaterialAdvertiser advertiser : advList) {
                List<QueryAllMaterialRespVo> queryAdvVideo = hotMaterialAdvertiserCostMapper.queryAllVideo(agentId, advertiser.getAdvertiserId(), corporateId,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
                redisUtils.setObjex(String.format(RedisKeyConstant.HOT_MATERIAL_DERIVE_VIDEO_AGENT_ADV_KEY, corporateId, agentId, advertiser.getAdvertiserId()), queryAdvVideo, 60 * 60 * 24);
            }
        }
    }
}

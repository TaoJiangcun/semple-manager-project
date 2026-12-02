package com.semple.manager.data.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.SquidLogUserCount;
import com.semple.manager.data.bean.SquidUserPage;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.SquidLogUserCountBean;
import com.semple.manager.data.mapper.SquidLogUserCountMapper;
import com.semple.manager.data.mapper.SquidUserPageMapper;
import com.semple.manager.data.service.SquidLogService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.data.vo.req.SquidLogReqVo;
import com.semple.manager.data.vo.resp.SquidLogRespVo;
import com.semple.manager.data.vo.resp.SquidUserPageRespVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SquidLogServiceImpl implements SquidLogService {

    @Autowired
    private SquidLogUserCountMapper squidLogUserCountMapper;

    @Autowired
    private SquidUserPageMapper squidUserPageMapper;

    @Autowired
    private DataConfig dataConfig;

    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private RedissonClientTemplate redissonClientTemplate;


    private static final String TABLE_NAME = "squid_user_page";

    @Override
    public void countSquidLog(Date date) {
        log.info("用户访问日志统计开始");
        String today = DateUtils.dateToStr(date, DateUtils.DATE_DEFAULT_SHORT_FORMAT);
        String todaySimple =DateUtils.dateToStr(date, DateUtils.DATE_FORMAT);
        String pattern = String.format(DataConstants.SQUID_LOG_USER_KEY, today, "*", "*");
        List<String> keys = redisUtils.scan(pattern, -1);
        if (CollectionUtils.isEmpty(keys)) {
            log.info("今日无用户访问日志");
            return;
        }
        // 按 serverIp 分组
        Map<String, List<String>> groupedKeys = keys.stream()
                .collect(Collectors.groupingBy(this::extractServerIpFromKey));

        for (Map.Entry<String, List<String>> group : groupedKeys.entrySet()) {
            String serverIp = group.getKey();
            List<String> userKeys = group.getValue();

            // 分批处理，避免单次事务过大
            List<List<String>> batches = Lists.partition(userKeys, 100); // e.g., 100

            for (List<String> batch : batches) {
                processBatch(batch, serverIp, todaySimple);
            }
        }
        log.info("用户访问日志统计完成");
    }


    private void processBatch(List<String> keys, String serverIp, String day) {
        List<SquidLogUserCount> countsToInsert = new ArrayList<>();
        List<SquidLogUserCount> countsToUpdate = new ArrayList<>();
        Map<String, List<SquidUserPage>> pageMap = new HashMap<>();
        SquidLogUserCountBean bean;
        List<SquidUserPage> pages; // 默认空列表
        for (String key : keys) {
            String userAccount = extractUserFromKey(key);
            boolean locked = false;
            // 锁key
            String lockKey = "lock:" + key;
            try {
                locked = redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 10, 3);
                if (!locked) {
                    log.warn("跳过锁竞争中的 key: {}", key);
                    continue;
                }
                bean = (SquidLogUserCountBean) redisUtils.getObj(key);
                if (bean == null) continue;
                // 安全复制 pages（避免 ConcurrentModification）
                pages = bean.getSquidUserPages() != null
                        ? new ArrayList<>(bean.getSquidUserPages())
                        : new ArrayList<>();
                bean.setSquidUserPages(new ArrayList<>()); // 清空
                redisUtils.setObjex(key, bean, 172800); // 更新缓存

            } catch (Exception e) {
                log.error("处理 key 失败: {}", key, e);
                continue;
            } finally {
                if (locked) redissonClientTemplate.unlock(lockKey);
            }

            // 准备 DB 实体
            SquidLogUserCount dbCount = new SquidLogUserCount();
            dbCount.setUserAccount(userAccount);
            dbCount.setServerIp(serverIp);
            dbCount.setUserLoginTotalNum(bean.getLoginTotalNum());
            dbCount.setTotalTraffic(bean.getTotalTraffic());
            dbCount.setViewPageNum(bean.getLoginTotalNum());
            dbCount.setLatestLoginTime(bean.getLatestLoginTime());
            if (squidLogUserCountMapper.getCount(userAccount, serverIp, day) > 0) {
                countsToUpdate.add(dbCount);
            } else {
                dbCount.setDay(new Date());
                countsToInsert.add(dbCount);
            }
            // 页面记录
            String tableName = TABLE_NAME + "_" + serverIp;
            pageMap.computeIfAbsent(tableName, k -> new ArrayList<>()).addAll(pages);
        }

        // 批量插入/更新用户统计
        if (!countsToInsert.isEmpty()) {
            log.info("批量添加用户统计{}", JsonUtils.toJson(countsToInsert));
            squidLogUserCountMapper.batchInsert(countsToInsert);
        }
        if (!countsToUpdate.isEmpty()) {
            log.info("批量更新用户统计{}", JsonUtils.toJson(countsToUpdate));
            squidLogUserCountMapper.batchUpdate(countsToUpdate,day);
        }

        // 批量插入页面记录（分表）
        for (Map.Entry<String, List<SquidUserPage>> entry : pageMap.entrySet()) {
            String table = entry.getKey();
            if (entry.getValue().isEmpty()) continue;

            if (squidUserPageMapper.checkTableExists(table) == 0) {
                squidUserPageMapper.createTable("CREATE TABLE `" + table + "` LIKE `" + TABLE_NAME + "`");
            }
            // 再次分页插入，防止大批次
            List<List<SquidUserPage>> pageBatches = Lists.partition(entry.getValue(), 500);
            for (List<SquidUserPage> batch : pageBatches) {
                squidUserPageMapper.batchInsert(batch, table);
            }
        }
    }

    // 安全提取 key 中的字段（建议使用正则或常量定义）
    private String extractUserFromKey(String key) {
        // 格式: squid:logs:user:count:%s:%s:%s
        String[] parts = key.split(":");
        return parts.length >= 6 ? parts[5] : "unknown";
    }

    private String extractServerIpFromKey(String key) {
        String[] parts = key.split(":");
        return parts.length >= 7 ? parts[6] : "unknown";
    }

    @Override
    public Page<SquidLogRespVo> getUserAccessLog(SquidLogReqVo reqVo) {
        String startDay = DateUtils.dateToStr(new Date(), DateUtils.DATE_FORMAT);
        String endDay = DateUtils.dateToStr(new Date(), DateUtils.DATE_FORMAT);
        String agentIpJson = dataConfig.agentIp;
        List<String> serverIps = new ArrayList<>();
        if (StringUtils.isNotBlank(agentIpJson)) {
            JSONObject agentIpJsonObject = new JSONObject(agentIpJson);
            JSONArray agentIpArray =agentIpJsonObject.getJSONArray(reqVo.getAgentType());
            for (int i = 0; i < agentIpArray.length(); i++){
                serverIps.add(agentIpArray.getString(i));
            }
        }
        reqVo.setServerIps(serverIps);
        List<String> acctounts = new ArrayList<>();
        if (StringUtils.isNotBlank(reqVo.getUserAccounts())){
            String accts = reqVo.getUserAccounts().trim().replaceAll("\n", ",");
            acctounts = new ArrayList<>(Arrays.asList(accts.split(",")));
        }
        reqVo.setAcctounts(acctounts);
        if (StringUtils.isNotBlank(reqVo.getDay())) {
            startDay = reqVo.getDay();
            endDay = reqVo.getDay();
        } else if (reqVo.getPeriodType().equals("day") && StringUtils.isBlank(reqVo.getDay())) {
            endDay = DateUtils.dateToStr(new Date(), DateUtils.DATE_FORMAT);
        } else if (reqVo.getPeriodType().equals("week") && StringUtils.isBlank(reqVo.getDay())) {
            startDay = DateUtils.getFirstDayOfWeek(new Date(), DateUtils.DATE_FORMAT);
        } else if (reqVo.getPeriodType().equals("month") && StringUtils.isBlank(reqVo.getDay())) {
            startDay = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT);
        }
        reqVo.setStartDay(startDay);
        reqVo.setEndDay(endDay);
        return squidLogUserCountMapper.getUserAccessLog(new Page(reqVo.getPageNum(), reqVo.getPageSize()), reqVo);
    }


    @Override
    public Page<SquidUserPageRespVo> getUserViewPage(String periodType, String day, String userAccount, String serverIp, Integer pageNum, Integer pageSize) {
        String startDay = DateUtils.dateToStr(new Date(), DateUtils.DATE_FORMAT);
        String endDay = DateUtils.dateToStr(new Date(), DateUtils.DATE_FORMAT);
        if (StringUtils.isNotBlank(day)) {
            startDay = day;
            endDay = day;
        } else if (periodType.equals("day") && StringUtils.isBlank(day)) {
            endDay = DateUtils.dateToStr(new Date(), DateUtils.DATE_FORMAT);
        } else if (periodType.equals("week") && StringUtils.isBlank(day)) {
            startDay = DateUtils.getFirstDayOfWeek(new Date(), DateUtils.DATE_FORMAT);
        } else if (periodType.equals("month") && StringUtils.isBlank(day)) {
            startDay = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT);
        }
        return squidUserPageMapper.getUserViewPage(new Page(pageNum, pageSize), startDay.concat(" 00:00:00"), endDay.concat(" 23:59:59"), userAccount, TABLE_NAME + "_" + serverIp);
    }
}

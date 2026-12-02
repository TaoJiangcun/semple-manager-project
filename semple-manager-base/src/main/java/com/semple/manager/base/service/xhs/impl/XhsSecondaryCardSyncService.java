package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.xhs.XhsTransRecordNewSecondary;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsTransRecordNewSecondaryMapper;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.out.vo.req.UpdateMessageReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** Rebuilds existing Feishu cards from committed order state; never changes orders or funds. */
@Component
@RequiredArgsConstructor
@Slf4j
public class XhsSecondaryCardSyncService {

    static final String PENDING_MAP_KEY = "xhs:secondary:cardSync:pending";
    private static final String APPLINK_PREFIX =
            "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=";

    private final XhsTransRecordNewSecondaryMapper transRecordMapper;
    private final AgentInfoMapper agentInfoMapper;
    private final RedisUtils redisUtils;
    private final FeiShuImFeignService feiShuImFeignService;
    private final RedissonClient redissonClient;
    private final PlatformTransactionManager transactionManager;

    /** Called after the business transaction commits. The ticket survives failed card updates. */
    public void requestRefresh(String batchId, Long corporateId) {
        validateRequest(batchId, corporateId);
        pending().put(taskKey(batchId, corporateId), UUID.randomUUID().toString());
        try {
            refreshNow(batchId, corporateId);
        } catch (Exception e) {
            log.warn("小红书二代卡片同步失败，保留重试任务，batchId:{},corporateId:{}", batchId, corporateId, e);
        }
    }

    /** Returns false when another process owns this batch; its pending ticket remains queued. */
    public boolean refreshNow(String batchId, Long corporateId) {
        validateRequest(batchId, corporateId);
        RLock lock = redissonClient.getLock(String.format(RedisKeyConstant.XHS_BATCH_CHANGE_STATUS_LOCK_KEY, batchId));
        boolean acquired;
        try {
            // No lease time: Redisson's watchdog keeps the lock alive during outbound calls.
            acquired = lock.tryLock(0, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw failure("等待卡片同步锁被中断");
        }
        if (!acquired) {
            return false;
        }
        try {
            RMap<String, String> tasks = pending();
            String taskKey = taskKey(batchId, corporateId);
            String ticket = tasks.get(taskKey);
            rebuildCards(batchId, corporateId);
            if (ticket != null) {
                // A new committed action can enqueue a newer ticket while this refresh is running.
                tasks.remove(taskKey, ticket);
            }
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Scheduled(initialDelay = 30_000, fixedDelay = 30_000)
    public void retryPending() {
        int processed = 0;
        try {
            for (String task : pending().keySet()) {
                if (processed++ >= 100) {
                    break;
                }
                try {
                    int separator = task.indexOf(':');
                    if (separator <= 0 || separator == task.length() - 1) {
                        throw failure("卡片同步任务格式错误");
                    }
                    refreshNow(task.substring(separator + 1), Long.valueOf(task.substring(0, separator)));
                } catch (Exception e) {
                    log.warn("重试小红书二代卡片同步失败，task:{}", task, e);
                }
            }
        } catch (Exception e) {
            log.warn("读取小红书二代卡片同步待办失败", e);
        }
    }

    private void rebuildCards(String batchId, Long corporateId) {
        // afterCommit can still have the old SqlSession bound to its thread. Read through a new
        // transaction so its first-level cache/snapshot cannot render pre-commit order statuses.
        TransactionTemplate snapshot = new TransactionTemplate(transactionManager);
        snapshot.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        snapshot.setReadOnly(true);
        List<XhsTransRecordNewSecondary> orders = snapshot.execute(status -> {
            List<XhsTransRecordNewSecondary> latest = transRecordMapper.selectList(
                    new LambdaQueryWrapper<XhsTransRecordNewSecondary>()
                            .eq(XhsTransRecordNewSecondary::getBatchId, batchId)
                            .orderByAsc(XhsTransRecordNewSecondary::getId));
            if (latest == null || latest.isEmpty()) { throw failure("未找到批次交易订单"); }
            validateOrderCompanies(latest, corporateId);
            return latest;
        });

        String rootKey = String.format(RedisKeyConstant.XHS_SECONDARY_CONFIRM_MSG_KEY, batchId);
        Map<String, Object> context = readMap(rootKey);
        boolean hadRootContext = context != null;
        if (context == null) {
            context = new LinkedHashMap<>(); // Old non-warning batches did not retain a root context.
        }
        bindCorporate(context, corporateId);
        context.put("batchId", batchId);

        Map<String, Map<String, Object>> cards = new LinkedHashMap<>();
        readCard(batchId, corporateId, cards);
        for (XhsTransRecordNewSecondary order : orders) {
            if (!batchId.equals(String.valueOf(order.getId()))) {
                readCard(String.valueOf(order.getId()), corporateId, cards);
            }
        }
        if (cards.isEmpty() || (hadRootContext && !cards.containsKey(batchId))) {
            // The MQ producer saves the context before publishing the initial card metadata.
            throw failure("飞书批次卡片尚未发布，稍后重试同步");
        }
        Map<String, Object> rootVariables = variables(cards.get(batchId));
        restoreLegacyHeader(context, rootVariables);

        String batchKey = String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY, batchId);
        Map<String, Object> batch = readMap(batchKey);
        if (batch == null) {
            if (orders.stream().anyMatch(order -> isStatus(order, TransferStatusEnum.WAIT)
                    || isStatus(order, TransferStatusEnum.WARN_WAIT))) {
                throw failure("批次交易上下文不存在，无法发布可执行卡片");
            }
            batch = new LinkedHashMap<>();
        }
        bindCorporate(batch, corporateId);
        batch.put("tranType", TransferTypeEnum.RECHARGE.getType());
        if (StringUtils.isBlank(text(context.get("businessType")))) {
            String businessType = text(batch.get("businessType"));
            if (StringUtils.isBlank(businessType)) {
                String oldType = label(text(rootVariables.get("content")), "资金账户类型：");
                businessType = "对公备款".equals(oldType) ? "BUSINESS_TO_BUSINESS"
                        : "对私备款".equals(oldType) ? "BUSINESS_TO_CONSUMER" : "";
            }
            context.put("businessType", businessType);
        }
        Map<String, Object> archive = mapCopy(batch.get("allBatchMap"));
        Map<String, Object> oldView = mapCopy(batch.get("batchMap"));
        oldView.forEach(archive::putIfAbsent);

        boolean hasWarning = orders.stream().anyMatch(order -> isStatus(order, TransferStatusEnum.WARN_WAIT));
        Map<String, Object> warnings = new LinkedHashMap<>();
        Map<String, Object> waiting = new LinkedHashMap<>();
        for (XhsTransRecordNewSecondary order : orders) {
            String id = String.valueOf(order.getId());
            Map<String, Object> detail = mapOrNull(archive.get(id));
            if (detail == null && (isStatus(order, TransferStatusEnum.WAIT) || isStatus(order, TransferStatusEnum.WARN_WAIT))) {
                detail = readMap(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, id));
                if (detail != null) {
                    bindCorporate(detail, corporateId);
                    archive.put(id, detail);
                }
            }
            if (detail != null) {
                bindCorporate(detail, corporateId);
                archive.put(id, detail);
            }
            boolean actionable = isStatus(order, TransferStatusEnum.WARN_WAIT) || isStatus(order, TransferStatusEnum.WAIT);
            if (actionable) {
                if (detail == null || detail.get("transDetail") == null || detail.get("transBill") == null) {
                    throw failure("订单明细缓存不存在，无法重建批次操作视图：" + id);
                }
                bindCorporate(detail, corporateId);
                (isStatus(order, TransferStatusEnum.WARN_WAIT) ? warnings : waiting).put(id, detail);
            }
        }

        List<Map<String, Object>> records = mergeRecords(context.get("transRecordArray"), orders, archive);
        context.put("transRecordArray", records);
        context.put("allBatchMap", archive);
        batch.put("allBatchMap", archive);
        // Keep the original warning URL permanently bound to warning orders. A stale cancel URL
        // must never turn into a result-stage failure action after all orders have continued.
        batch.put("batchMap", warnings);
        batch.put("expectedTranStatus", TransferStatusEnum.WARN_WAIT.getStatus());
        batch.put("originalBatchId", batchId);
        String resultActionId = text(context.get("resultActionId"));
        if (!hasWarning && !waiting.isEmpty() && StringUtils.isBlank(resultActionId)) {
            resultActionId = String.valueOf(IdWorker.getId());
            context.put("resultActionId", resultActionId);
        }
        // Persist the complete archive before publishing a new set of executable buttons.
        cacheRequired(batchKey, batch);
        cacheRequired(rootKey, context);
        if (StringUtils.isNotBlank(resultActionId)) {
            Map<String, Object> resultView = new LinkedHashMap<>(batch);
            resultView.put("batchMap", hasWarning ? Collections.emptyMap() : waiting);
            resultView.put("expectedTranStatus", TransferStatusEnum.WAIT.getStatus());
            cacheRequired(String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY, resultActionId), resultView);
        }
        String token = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (StringUtils.isBlank(token)) {
            throw failure("未获取飞书租户Token");
        }
        if (cards.containsKey(batchId)) {
            updateCard(batchId, hasWarning || StringUtils.isBlank(resultActionId) ? batchId : resultActionId,
                    false, corporateId, token, context, orders, records, cards.get(batchId));
        }
        for (int index = 0; index < orders.size(); index++) {
            XhsTransRecordNewSecondary order = orders.get(index);
            String id = String.valueOf(order.getId());
            if (!id.equals(batchId) && cards.containsKey(id)) {
                refreshSingleOperationView(id, batchId, corporateId, order, archive.get(id), batch);
                updateCard(id, id, true, corporateId, token, context, Collections.singletonList(order),
                        Collections.singletonList(records.get(index)), cards.get(id));
            }
        }
    }

    private void updateCard(String id, String actionId, boolean singleCard, Long corporateId, String token, Map<String, Object> context,
            List<XhsTransRecordNewSecondary> orders, List<Map<String, Object>> records, Map<String, Object> metadata) {
        if (StringUtils.isBlank(text(metadata.get("messageId"))) || StringUtils.isBlank(text(metadata.get("templateId")))) {
            throw failure("飞书卡片元数据不完整：" + id);
        }
        boolean warning = orders.stream().anyMatch(order -> isStatus(order, TransferStatusEnum.WARN_WAIT));
        boolean waiting = orders.stream().anyMatch(order -> isStatus(order, TransferStatusEnum.WAIT));
        // A single result card can survive a failed continue transaction. It cannot use the
        // batch continue route with an order ID; the operator must retry the single continue API.
        boolean disabled = (!warning && !waiting) || (singleCard && warning);
        boolean warningButtons = warning && !singleCard;
        Map<String, Object> variables = variables(metadata);
        variables.put("title", warning ? firstText(context.get("title"), "政策预警提醒")
                : waiting ? "有交易订单待确认" : "交易处理结果");
        variables.put("content", buildContent(context, orders, records));
        variables.put("buttonName", warningButtons ? "终止交易" : "交易失败");
        variables.put("buttonName2", warningButtons ? "继续交易" : "交易成功");
        variables.put("main_disable", disabled);
        variables.put("secondary_disable", disabled);
        String domain = firstText(context.get("agentDomain"), domainFromVariables(variables));
        if (StringUtils.isNotBlank(domain)) {
            variables.put("url", actionUrl(domain, warningButtons ? "trancancel" : "transerror", actionId));
            variables.put("url2", actionUrl(domain, warningButtons ? "trancontinue" : "transuccess", actionId));
        } else if (!disabled) {
            throw failure("代理商域名未配置");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("template_id", metadata.get("templateId"));
        data.put("template_variable", variables);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "template");
        payload.put("data", data);
        UpdateMessageReqVo request = new UpdateMessageReqVo();
        request.setTenantAccessToken(token);
        request.setMessageId(text(metadata.get("messageId")));
        request.setContent(JsonUtils.toJson(payload));
        Result<Boolean> result = feiShuImFeignService.updateMessage(request);
        if (result == null || !ResponseExceptionEnum.SUCCESS.getCode().equals(result.getCode())
                || !Boolean.TRUE.equals(result.getData())) {
            throw failure("更新飞书卡片失败：" + id);
        }
        Map<String, Object> refreshedMetadata = new LinkedHashMap<>(metadata);
        refreshedMetadata.put("corporateId", corporateId);
        refreshedMetadata.put("templateVariable", JsonUtils.toJson(variables));
        cacheRequired(String.format(RedisKeyConstant.FEISHU_MESSAGE_CONTENT_KEY, id), refreshedMetadata);
    }

    private void refreshSingleOperationView(String id, String batchId, Long corporateId,
            XhsTransRecordNewSecondary order, Object detail, Map<String, Object> rootBatch) {
        String key = String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY, id);
        Map<String, Object> view = readMap(key);
        if (view == null) { view = new LinkedHashMap<>(rootBatch); }
        bindCorporate(view, corporateId);
        Map<String, Object> archive = new LinkedHashMap<>();
        if (detail != null) { archive.put(id, detail); }
        view.put("allBatchMap", archive);
        view.put("batchMap", isStatus(order, TransferStatusEnum.WAIT) ? archive : Collections.emptyMap());
        view.put("expectedTranStatus", TransferStatusEnum.WAIT.getStatus());
        view.put("tranType", TransferTypeEnum.RECHARGE.getType());
        view.put("singleOrderId", id);
        view.put("originalBatchId", batchId);
        cacheRequired(key, view);
    }

    private String buildContent(Map<String, Object> context, List<XhsTransRecordNewSecondary> orders,
            List<Map<String, Object>> records) {
        StringBuilder content = new StringBuilder("交易类型：充值\n所属平台：小红书\n所属代理商：")
                .append(text(context.get("agentName"))).append("\n所属客户：").append(text(context.get("custName"))).append("\n\n");
        for (int index = 0; index < orders.size(); index++) {
            Map<String, Object> record = records.get(index);
            content.append("订单ID：").append(orders.get(index).getId())
                    .append("\n子账户ID：").append(text(record.get("subAdvertiserId")))
                    .append("\n投放账户ID：").append(text(record.get("campaignAccountId")))
                    .append("\n账户名称：").append(text(record.get("subAdvertiserName")))
                    .append("\n邮箱：").append(text(record.get("email")))
                    .append("\n资金账户：").append(firstText(record.get("customerReserveName"), context.get("customerReserveName")))
                    .append("\n资金账户类型：").append("BUSINESS_TO_BUSINESS".equals(context.get("businessType")) ? "对公备款"
                            : "BUSINESS_TO_CONSUMER".equals(context.get("businessType")) ? "对私备款" : "")
                    .append("\n充值金额：").append(text(record.get("amount")))
                    .append("\n客户政策：").append(text(record.get("rebatePolicy"))).append("(").append(text(record.get("rebateTypeName"))).append(")")
                    .append("\n客户应付金额：").append(text(record.get("rebateAmount")))
                    .append("\n端口政策：").append(text(record.get("agentRebatePolicy"))).append("(").append(text(record.get("agentRebateTypeName"))).append(")")
                    .append("\n端口应付金额：").append(text(record.get("agentRebateAmount")));
            if (record.containsKey("privateProfit")) {
                content.append("\n对私转换比例：").append(text(record.get("privateProfit")))
                        .append("\n转换金额：").append(text(record.get("transferAmt")));
            }
            TransferStatusEnum status = orders.get(index).getTranStatus() == null ? null
                    : TransferStatusEnum.getByStatus(orders.get(index).getTranStatus());
            content.append("\n当前状态：").append(status == null ? "未知状态" : status.getMsg());
            if (StringUtils.isNotBlank(orders.get(index).getReason())) {
                content.append("\n原因：").append(orders.get(index).getReason());
            }
            content.append("\n\n");
        }
        return content.toString();
    }

    private List<Map<String, Object>> mergeRecords(Object cachedRecords, List<XhsTransRecordNewSecondary> orders,
            Map<String, Object> archive) {
        List<Map<String, Object>> candidates = new ArrayList<>();
        if (cachedRecords instanceof Collection<?>) {
            for (Object record : (Collection<?>) cachedRecords) {
                Map<String, Object> candidate = mapOrNull(record);
                if (candidate != null) { candidates.add(candidate); }
            }
        }
        Set<Map<String, Object>> used = Collections.newSetFromMap(new IdentityHashMap<>());
        List<Map<String, Object>> result = new ArrayList<>();
        for (XhsTransRecordNewSecondary order : orders) {
            Map<String, Object> record = candidates.stream()
                    .filter(candidate -> String.valueOf(order.getId()).equals(text(candidate.get("id"))))
                    .findFirst().orElse(null);
            if (record == null) {
                record = candidates.stream().filter(candidate -> !used.contains(candidate)
                        && StringUtils.isBlank(text(candidate.get("id")))
                        && Objects.equals(order.getTranInAdvId(), text(candidate.get("subAdvertiserId"))))
                        .findFirst().orElse(null);
            }
            if (record != null) { used.add(record); }
            Map<String, Object> merged = detailRecord(archive.get(String.valueOf(order.getId())));
            if (record != null) { merged.putAll(record); }
            merged.put("id", String.valueOf(order.getId()));
            putPresent(merged, "subAdvertiserId", order.getTranInAdvId());
            putPresent(merged, "subAdvertiserName", order.getTranInAdvName());
            putPresent(merged, "amount", order.getAmount());
            //putPresent(merged, "rebateAmount", order.getRebateAmount());
            putPresent(merged, "rebatePolicy", order.getRebatePolicy());
            putPresent(merged, "rebateTypeName", order.getRebateTypeName());
            putPresent(merged, "agentRebateAmount", order.getAgentRebateAmount());
            merged.put("tranStatus", order.getTranStatus());
            result.add(merged);
        }
        return result;
    }

    private Map<String, Object> detailRecord(Object detailValue) {
        Map<String, Object> detail = mapOrNull(detailValue);
        if (detail == null || !(detail.get("transDetail") instanceof Collection<?>)) { return new LinkedHashMap<>(); }
        Collection<?> details = (Collection<?>) detail.get("transDetail");
        if (details.isEmpty()) { return new LinkedHashMap<>(); }
        Object first = details.iterator().next();
        Map<String, Object> record = mapOrNull(first);
        if (record == null && first != null) {
            record = JsonUtils.fromJsonMapDeserializer(JsonUtils.toJson(first), Map.class);
        }
        return record == null ? new LinkedHashMap<>() : new LinkedHashMap<>(record);
    }

    private void validateOrderCompanies(List<XhsTransRecordNewSecondary> orders, Long corporateId) {
        Set<Long> checked = new HashSet<>();
        for (XhsTransRecordNewSecondary order : orders) {
            if (!Objects.equals(order.getTranType(), TransferTypeEnum.RECHARGE.getType())) {
                throw failure("卡片同步仅支持充值订单");
            }
            if (order.getAgentId() == null) { throw failure("订单代理商不存在"); }
            if (checked.add(order.getAgentId())) {
                AgentInfo agent = agentInfoMapper.selectById(order.getAgentId());
                if (agent == null || !corporateId.equals(agent.getCorporateId())) {
                    throw failure("订单不属于当前公司");
                }
            }
        }
    }

    private void readCard(String id, Long corporateId, Map<String, Map<String, Object>> cards) {
        Map<String, Object> card = readMap(String.format(RedisKeyConstant.FEISHU_MESSAGE_CONTENT_KEY, id));
        if (card != null) { bindCorporate(card, corporateId); cards.put(id, card); }
    }

    private void restoreLegacyHeader(Map<String, Object> context, Map<String, Object> oldVariables) {
        context.putIfAbsent("title", oldVariables.get("title"));
        String oldContent = text(oldVariables.get("content"));
        context.putIfAbsent("agentName", label(oldContent, "所属代理商："));
        context.putIfAbsent("custName", label(oldContent, "所属客户："));
        context.putIfAbsent("customerReserveName", label(oldContent, "资金账户："));
        if (StringUtils.isBlank(text(context.get("agentDomain")))) {
            context.put("agentDomain", domainFromVariables(oldVariables));
        }
    }

    private Map<String, Object> variables(Map<String, Object> metadata) {
        if (metadata == null || metadata.get("templateVariable") == null) { return new LinkedHashMap<>(); }
        Object value = metadata.get("templateVariable");
        if (value instanceof Map<?, ?>) { return mapCopy(value); }
        return new LinkedHashMap<>(JsonUtils.fromJsonMapDeserializer(String.valueOf(value), Map.class));
    }

    private String domainFromVariables(Map<String, Object> variables) {
        for (String field : Arrays.asList("url", "url2")) {
            String url = text(variables.get(field));
            int parameter = url.indexOf("url=");
            String decoded = URLDecoder.decode(parameter < 0 ? url : url.substring(parameter + 4), StandardCharsets.UTF_8);
            int route = decoded.indexOf("/#/");
            if (route > 0) { return decoded.substring(0, route); }
        }
        return "";
    }

    private String actionUrl(String domain, String action, String id) {
        return APPLINK_PREFIX + URLEncoder.encode(domain + "/#/" + action + "/" + id + "?platform=xhs", StandardCharsets.UTF_8);
    }

    private void bindCorporate(Map<String, Object> value, Long corporateId) {
        if (value.get("corporateId") != null && !String.valueOf(corporateId).equals(String.valueOf(value.get("corporateId")))) {
            throw failure("交易缓存不属于当前公司");
        }
        value.put("corporateId", corporateId);
    }

    private void cacheRequired(String key, Object value) {
        if (!"OK".equals(redisUtils.setObj(key, value))) { throw failure("卡片同步上下文保存失败"); }
    }

    private Map<String, Object> readMap(String key) { return mapOrNull(redisUtils.getObj(key)); }

    private Map<String, Object> mapOrNull(Object value) {
        if (!(value instanceof Map<?, ?>)) { return null; }
        return mapCopy(value);
    }

    private Map<String, Object> mapCopy(Object value) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (value instanceof Map<?, ?>) {
            ((Map<?, ?>) value).forEach((key, item) -> result.put(String.valueOf(key), item));
        }
        return result;
    }

    private void putPresent(Map<String, Object> map, String key, Object value) {
        if (value != null && !(value instanceof String && StringUtils.isBlank((String) value))) { map.put(key, value); }
    }

    private String label(String content, String label) {
        for (String line : content.split("\\R")) {
            if (line.startsWith(label)) { return line.substring(label.length()); }
        }
        return "";
    }

    private String firstText(Object first, Object second) { return StringUtils.isNotBlank(text(first)) ? text(first) : text(second); }
    private String text(Object value) { return value == null ? "" : String.valueOf(value); }
    private boolean isStatus(XhsTransRecordNewSecondary order, TransferStatusEnum status) { return Objects.equals(order.getTranStatus(), status.getStatus()); }
    private String taskKey(String batchId, Long corporateId) { return corporateId + ":" + batchId; }
    private RMap<String, String> pending() { return redissonClient.getMap(PENDING_MAP_KEY); }
    private BaseServiceException failure(String message) { return new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), message); }

    private void validateRequest(String batchId, Long corporateId) {
        if (StringUtils.isBlank(batchId) || corporateId == null) { throw failure("批次和公司不能为空"); }
    }
}

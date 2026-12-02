package com.semple.manager.out.service.feishu.impl;

import com.lark.oapi.Client;
import com.lark.oapi.core.request.RequestOptions;
import com.lark.oapi.service.contact.v3.model.AvatarInfo;
import com.lark.oapi.service.contact.v3.model.ChildrenDepartmentReq;
import com.lark.oapi.service.contact.v3.model.ChildrenDepartmentResp;
import com.lark.oapi.service.contact.v3.model.Department;
import com.lark.oapi.service.contact.v3.model.FindByDepartmentUserReq;
import com.lark.oapi.service.contact.v3.model.FindByDepartmentUserResp;
import com.lark.oapi.service.contact.v3.model.User;
import com.lark.oapi.service.contact.v3.model.UserOrder;
import com.lark.oapi.service.contact.v3.model.UserStatus;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.FeishuDepartmentBatchSyncReqVo;
import com.semple.manager.base.vo.req.FeishuUserBatchSyncReqVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.FeishuDirectoryBatchSyncRespVo;
import com.semple.manager.common.service.feishu.FeishuAuthService;
import com.semple.manager.feign.base.CorporateConfigFeignService;
import com.semple.manager.feign.base.FeishuDirectorySyncFeignService;
import com.semple.manager.out.vo.resp.FeishuDirectorySyncStatusRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * 飞书通讯录全量同步异步执行器。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeishuDirectorySyncWorker {

    private static final String ROOT_DEPARTMENT_ID = "0";
    private static final String ID_TYPE_OPEN_ID = "open_id";
    private static final String DEPARTMENT_ID_TYPE_OPEN = "open_department_id";
    private static final int PAGE_SIZE = 50;
    private static final int BATCH_SIZE = 100;
    private static final int MAX_RETRY_COUNT = 3;
    private static final int STATUS_EXPIRE_SECONDS = 24 * 60 * 60;
    private static final int LARGE_DEPARTMENT_ERROR_CODE = 43010;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RedisUtils redisUtils;
    private final CorporateConfigFeignService corporateConfigFeignService;
    private final FeishuAuthService feishuAuthService;
    private final FeishuDirectorySyncFeignService feishuDirectorySyncFeignService;

    /**
     * 异步执行全量同步，锁由任务发起服务提前获取。
     */
    @Async
    public void executeAsync(Long corporateId, String taskId) {
        String lockKey = String.format(RedisKeyConstant.FEISHU_DIRECTORY_SYNC_LOCK_KEY, corporateId);
        FeishuDirectorySyncStatusRespVo status = createRunningStatus(corporateId, taskId);
        try {
            FeishuClientContext context = buildClientContext(corporateId);

            List<FeishuDepartmentBatchSyncReqVo.DepartmentItem> departments =
                    fetchAllDepartments(context.getClient(), context.getRequestOptions());
            sortDepartmentsByLevel(departments);
            status.setDepartmentTotal(departments.size());
            status.setMessage("飞书部门拉取完成，正在写入部门数据");
            saveStatus(status);
            syncDepartmentBatches(corporateId, departments, status, false);

            List<FeishuUserBatchSyncReqVo.UserItem> users =
                    fetchAllUsers(context.getClient(), context.getRequestOptions(), departments);
            status.setUserTotal(users.size());
            status.setMessage("飞书用户拉取完成，正在写入用户数据");
            saveStatus(status);
            syncUserBatches(corporateId, users, status);

            status.setMessage("用户数据写入完成，正在补齐部门负责人");
            saveStatus(status);
            syncDepartmentBatches(corporateId,departments, status, true);

            status.setStatus(status.getFailedCount() > 0 ? "PARTIAL_SUCCESS" : "SUCCESS");
            status.setMessage(status.getFailedCount() > 0
                    ? "飞书通讯录同步完成，部分数据处理失败，请查看服务日志"
                    : "飞书通讯录全量同步完成");
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            status.setStatus("FAILED");
            status.setMessage(StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "飞书通讯录全量同步失败");
            log.error("飞书通讯录全量同步失败，corporateId={}, taskId={}", corporateId, taskId, e);
        } finally {
            status.setFinishTime(LocalDateTime.now().format(TIME_FORMATTER));
            try {
                saveStatus(status);
            } finally {
                // 即使状态写入异常，也必须释放本次任务持有的分布式锁。
                redisUtils.unlock(lockKey, taskId);
            }
        }
    }

    private FeishuClientContext buildClientContext(Long corporateId) {
        Result<CorporateConfigRespVo> configResult =
                corporateConfigFeignService.selectOne(corporateId, "APP_CONFIG_INFO");
        if (configResult == null || configResult.fail() || configResult.getData() == null
                || !StringUtils.hasLength(configResult.getData().getConfig())) {
            throw new IllegalStateException("未获取到公司飞书应用配置");
        }

        JSONObject appConfig = new JSONObject(configResult.getData().getConfig());
        String appId = appConfig.optString("appId");
        String appSecret = appConfig.optString("appSecret");
        if (!StringUtils.hasLength(appId) || !StringUtils.hasLength(appSecret)) {
            throw new IllegalStateException("公司飞书应用配置缺少appId或appSecret");
        }

        String tokenKey = String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId);
        String tenantAccessToken = redisUtils.get(tokenKey);
        if (!StringUtils.hasLength(tenantAccessToken)) {
            Map<String, Object> tokenResult = feishuAuthService.getTenantAccessToken(appId, appSecret);
            if (CollectionUtils.isEmpty(tokenResult) || tokenResult.get("tenantAccessToken") == null) {
                throw new IllegalStateException("获取飞书tenant_access_token失败");
            }
            tenantAccessToken = tokenResult.get("tenantAccessToken").toString();
            int expire = Integer.parseInt(tokenResult.get("expire").toString());
            redisUtils.set(tokenKey, tenantAccessToken, expire);
        }

        Client client = Client.newBuilder(appId, appSecret).build();
        RequestOptions requestOptions = RequestOptions.newBuilder()
                .tenantAccessToken(tenantAccessToken)
                .build();
        return new FeishuClientContext(client, requestOptions);
    }

    private List<FeishuDepartmentBatchSyncReqVo.DepartmentItem> fetchAllDepartments(
            Client client, RequestOptions requestOptions) throws Exception {
        try {
            return fetchDepartmentsRecursively(client, requestOptions);
        } catch (LargeDepartmentException e) {
            log.info("飞书根部门数据量过大，改为逐级拉取部门");
            return fetchDepartmentsLevelByLevel(client, requestOptions);
        }
    }

    private List<FeishuDepartmentBatchSyncReqVo.DepartmentItem> fetchDepartmentsRecursively(
            Client client, RequestOptions requestOptions) throws Exception {
        Map<String, FeishuDepartmentBatchSyncReqVo.DepartmentItem> departmentMap = new LinkedHashMap<>();
        String pageToken = null;
        do {
            ChildrenDepartmentReq req = ChildrenDepartmentReq.newBuilder()
                    .departmentId(ROOT_DEPARTMENT_ID)
                    .departmentIdType(DEPARTMENT_ID_TYPE_OPEN)
                    .userIdType(ID_TYPE_OPEN_ID)
                    .fetchChild(true)
                    .pageSize(PAGE_SIZE)
                    .pageToken(pageToken)
                    .build();
            ChildrenDepartmentResp resp = queryDepartments(client, req, requestOptions);
            if (resp.getCode() == LARGE_DEPARTMENT_ERROR_CODE) {
                throw new LargeDepartmentException();
            }
            checkDepartmentResponse(resp, ROOT_DEPARTMENT_ID);
            if (resp.getData().getItems() != null) {
                for (Department department : resp.getData().getItems()) {
                    FeishuDepartmentBatchSyncReqVo.DepartmentItem item = convertDepartment(department);
                    departmentMap.put(item.getOpenDepartmentId(), item);
                }
            }
            pageToken = Boolean.TRUE.equals(resp.getData().getHasMore()) ? resp.getData().getPageToken() : null;
        } while (StringUtils.hasLength(pageToken));
        return new ArrayList<>(departmentMap.values());
    }

    private List<FeishuDepartmentBatchSyncReqVo.DepartmentItem> fetchDepartmentsLevelByLevel(
            Client client, RequestOptions requestOptions) throws Exception {
        Map<String, FeishuDepartmentBatchSyncReqVo.DepartmentItem> departmentMap = new LinkedHashMap<>();
        Queue<String> departmentQueue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        departmentQueue.offer(ROOT_DEPARTMENT_ID);
        while (!departmentQueue.isEmpty()) {
            String parentDepartmentId = departmentQueue.poll();
            if (!visited.add(parentDepartmentId)) {
                continue;
            }
            String pageToken = null;
            do {
                ChildrenDepartmentReq req = ChildrenDepartmentReq.newBuilder()
                        .departmentId(parentDepartmentId)
                        .departmentIdType(DEPARTMENT_ID_TYPE_OPEN)
                        .userIdType(ID_TYPE_OPEN_ID)
                        .fetchChild(false)
                        .pageSize(PAGE_SIZE)
                        .pageToken(pageToken)
                        .build();
                ChildrenDepartmentResp resp = queryDepartments(client, req, requestOptions);
                checkDepartmentResponse(resp, parentDepartmentId);
                if (resp.getData().getItems() != null) {
                    for (Department department : resp.getData().getItems()) {
                        FeishuDepartmentBatchSyncReqVo.DepartmentItem item = convertDepartment(department);
                        departmentMap.put(item.getOpenDepartmentId(), item);
                        departmentQueue.offer(item.getOpenDepartmentId());
                    }
                }
                pageToken = Boolean.TRUE.equals(resp.getData().getHasMore())
                        ? resp.getData().getPageToken() : null;
            } while (StringUtils.hasLength(pageToken));
        }
        return new ArrayList<>(departmentMap.values());
    }

    private ChildrenDepartmentResp queryDepartments(Client client, ChildrenDepartmentReq req,
                                                       RequestOptions requestOptions) throws Exception {
        ChildrenDepartmentResp lastResponse = null;
        for (int attempt = 1; attempt <= MAX_RETRY_COUNT; attempt++) {
            lastResponse = client.contact().department().children(req, requestOptions);
            if (lastResponse != null && (lastResponse.success()
                    || lastResponse.getCode() == LARGE_DEPARTMENT_ERROR_CODE)) {
                return lastResponse;
            }
            waitBeforeRetry(attempt);
        }
        return lastResponse;
    }

    private void checkDepartmentResponse(ChildrenDepartmentResp resp, String departmentId) {
        if (resp == null || !resp.success() || resp.getData() == null) {
            throw new IllegalStateException("获取飞书子部门失败，departmentId=" + departmentId
                    + buildResponseError(resp));
        }
    }

    private List<FeishuUserBatchSyncReqVo.UserItem> fetchAllUsers(
            Client client, RequestOptions requestOptions,
            List<FeishuDepartmentBatchSyncReqVo.DepartmentItem> departments) throws Exception {
        Map<String, FeishuUserBatchSyncReqVo.UserItem> userMap = new LinkedHashMap<>();
        List<String> departmentIds = new ArrayList<>();
        departmentIds.add(ROOT_DEPARTMENT_ID);
        departments.forEach(item -> departmentIds.add(item.getOpenDepartmentId()));

        for (String departmentId : departmentIds) {
            String pageToken = null;
            do {
                FindByDepartmentUserReq req = FindByDepartmentUserReq.newBuilder()
                        .userIdType(ID_TYPE_OPEN_ID)
                        .departmentIdType(DEPARTMENT_ID_TYPE_OPEN)
                        .departmentId(departmentId)
                        .pageSize(PAGE_SIZE)
                        .pageToken(pageToken)
                        .build();
                FindByDepartmentUserResp resp = queryUsers(client, req, requestOptions);
                checkUserResponse(resp, departmentId);
                if (resp.getData().getItems() != null) {
                    for (User user : resp.getData().getItems()) {
                        FeishuUserBatchSyncReqVo.UserItem item = convertUser(user);
                        userMap.put(item.getOpenUserId(), item);
                    }
                }
                pageToken = Boolean.TRUE.equals(resp.getData().getHasMore())
                        ? resp.getData().getPageToken() : null;
            } while (StringUtils.hasLength(pageToken));
        }
        return new ArrayList<>(userMap.values());
    }

    private FindByDepartmentUserResp queryUsers(Client client, FindByDepartmentUserReq req,
                                                  RequestOptions requestOptions) throws Exception {
        FindByDepartmentUserResp lastResponse = null;
        for (int attempt = 1; attempt <= MAX_RETRY_COUNT; attempt++) {
            lastResponse = client.contact().user().findByDepartment(req, requestOptions);
            if (lastResponse != null && lastResponse.success()) {
                return lastResponse;
            }
            waitBeforeRetry(attempt);
        }
        return lastResponse;
    }

    private void checkUserResponse(FindByDepartmentUserResp resp, String departmentId) {
        if (resp == null || !resp.success() || resp.getData() == null) {
            throw new IllegalStateException("获取飞书部门用户失败，departmentId=" + departmentId
                    + buildResponseError(resp));
        }
    }

    private FeishuDepartmentBatchSyncReqVo.DepartmentItem convertDepartment(Department department) {
        FeishuDepartmentBatchSyncReqVo.DepartmentItem item =
                new FeishuDepartmentBatchSyncReqVo.DepartmentItem();
        item.setOpenDepartmentId(department.getOpenDepartmentId());
        item.setDepartmentName(department.getName());
        item.setParentOpenDepartmentId(department.getParentDepartmentId());
        item.setLeaderOpenUserId(department.getLeaderUserId());
        item.setOrderNum(parseOrder(department.getOrder()));
        item.setDeleted(department.getStatus() != null
                && Boolean.TRUE.equals(department.getStatus().getIsDeleted()));
        return item;
    }

    private FeishuUserBatchSyncReqVo.UserItem convertUser(User user) {
        FeishuUserBatchSyncReqVo.UserItem item = new FeishuUserBatchSyncReqVo.UserItem();
        item.setOpenUserId(user.getOpenId());
        item.setUserName(user.getName());
        item.setEmail(user.getEmail());
        if (StringUtils.hasLength(user.getMobile())) {
            // 保持现有手机号逻辑，直接去除返回值前三位。
            item.setMobile(user.getMobile().substring(3));
        }
        item.setGender(convertGender(user.getGender()));
        AvatarInfo avatar = user.getAvatar();
        item.setAvatar(avatar == null ? null : avatar.getAvatarOrigin());
        item.setPrimaryOpenDepartmentId(resolvePrimaryDepartment(user));
        item.setStatus(convertUserStatus(user.getStatus()));
        item.setDeleted(false);
        return item;
    }

    private String resolvePrimaryDepartment(User user) {
        if (user.getOrders() != null) {
            for (UserOrder order : user.getOrders()) {
                if (Boolean.TRUE.equals(order.getIsPrimaryDept())) {
                    return order.getDepartmentId();
                }
            }
        }
        return user.getDepartmentIds() == null || user.getDepartmentIds().length == 0
                ? null : user.getDepartmentIds()[0];
    }

    private String convertGender(Integer gender) {
        if (gender == null || gender == 0 || gender == 3) {
            return "CONFIDENTIALITY";
        }
        return gender == 1 ? "MALE" : "FEMALE";
    }

    private String convertUserStatus(UserStatus status) {
        if (status == null) {
            return "EMPLOYED";
        }
        boolean unavailable = Boolean.TRUE.equals(status.getIsFrozen())
                || Boolean.TRUE.equals(status.getIsResigned())
                || Boolean.TRUE.equals(status.getIsExited())
                || Boolean.TRUE.equals(status.getIsUnjoin())
                || Boolean.FALSE.equals(status.getIsActivated());
        return unavailable ? "RESIGNATION" : "EMPLOYED";
    }

    private void syncDepartmentBatches(Long corporateId,
                                       List<FeishuDepartmentBatchSyncReqVo.DepartmentItem> departments,
                                       FeishuDirectorySyncStatusRespVo status, boolean leaderPhase) {
        for (int from = 0; from < departments.size(); from += BATCH_SIZE) {
            int to = Math.min(from + BATCH_SIZE, departments.size());
            FeishuDepartmentBatchSyncReqVo reqVo = new FeishuDepartmentBatchSyncReqVo();
            reqVo.setCorporateId(corporateId);
            reqVo.setDepartments(new ArrayList<>(departments.subList(from, to)));
            Result<FeishuDirectoryBatchSyncRespVo> result = leaderPhase
                    ? feishuDirectorySyncFeignService.syncDepartmentLeaders(reqVo)
                    : feishuDirectorySyncFeignService.syncDepartments(reqVo);
            FeishuDirectoryBatchSyncRespVo data = requireBatchResult(result, "部门批量同步失败");
            if (!leaderPhase) {
                status.setDepartmentCreated(status.getDepartmentCreated() + data.getCreatedCount());
                status.setDepartmentUpdated(status.getDepartmentUpdated() + data.getUpdatedCount());
            }
            status.setFailedCount(status.getFailedCount() + data.getFailedCount());
            saveStatus(status);
        }
    }

    private void syncUserBatches(Long corporateId,
                                 List<FeishuUserBatchSyncReqVo.UserItem> users,
                                 FeishuDirectorySyncStatusRespVo status) {
        for (int from = 0; from < users.size(); from += BATCH_SIZE) {
            int to = Math.min(from + BATCH_SIZE, users.size());
            FeishuUserBatchSyncReqVo reqVo = new FeishuUserBatchSyncReqVo();
            reqVo.setCorporateId(corporateId);
            reqVo.setUsers(new ArrayList<>(users.subList(from, to)));
            Result<FeishuDirectoryBatchSyncRespVo> result =
                    feishuDirectorySyncFeignService.syncUsers(reqVo);
            FeishuDirectoryBatchSyncRespVo data = requireBatchResult(result, "用户批量同步失败");
            status.setUserCreated(status.getUserCreated() + data.getCreatedCount());
            status.setUserUpdated(status.getUserUpdated() + data.getUpdatedCount());
            status.setFailedCount(status.getFailedCount() + data.getFailedCount());
            saveStatus(status);
        }
    }

    private FeishuDirectoryBatchSyncRespVo requireBatchResult(
            Result<FeishuDirectoryBatchSyncRespVo> result, String defaultMessage) {
        if (result == null || result.fail() || result.getData() == null) {
            throw new IllegalStateException(result == null || !StringUtils.hasLength(result.getMsg())
                    ? defaultMessage : result.getMsg());
        }
        return result.getData();
    }

    private void sortDepartmentsByLevel(List<FeishuDepartmentBatchSyncReqVo.DepartmentItem> departments) {
        Map<String, FeishuDepartmentBatchSyncReqVo.DepartmentItem> departmentMap = new HashMap<>();
        departments.forEach(item -> departmentMap.put(item.getOpenDepartmentId(), item));
        departments.sort(Comparator.comparingInt(item -> calculateDepartmentDepth(item, departmentMap)));
    }

    private int calculateDepartmentDepth(FeishuDepartmentBatchSyncReqVo.DepartmentItem item,
                                         Map<String, FeishuDepartmentBatchSyncReqVo.DepartmentItem> departmentMap) {
        int depth = 0;
        String parentId = item.getParentOpenDepartmentId();
        Set<String> visited = new HashSet<>();
        while (StringUtils.hasLength(parentId) && !ROOT_DEPARTMENT_ID.equals(parentId)
                && visited.add(parentId) && depth <= departmentMap.size()) {
            depth++;
            FeishuDepartmentBatchSyncReqVo.DepartmentItem parent = departmentMap.get(parentId);
            parentId = parent == null ? null : parent.getParentOpenDepartmentId();
        }
        return depth;
    }

    private Integer parseOrder(String order) {
        if (!StringUtils.hasLength(order)) {
            return 1;
        }
        try {
            return Integer.parseInt(order);
        } catch (NumberFormatException e) {
            log.warn("飞书部门排序值无法转换为整数，order={}", order);
            return 1;
        }
    }

    private String buildResponseError(ChildrenDepartmentResp resp) {
        return resp == null ? "，飞书接口无响应" : "，code=" + resp.getCode() + "，msg=" + resp.getMsg()
                + "，requestId=" + resp.getRequestId();
    }

    private String buildResponseError(FindByDepartmentUserResp resp) {
        return resp == null ? "，飞书接口无响应" : "，code=" + resp.getCode() + "，msg=" + resp.getMsg()
                + "，requestId=" + resp.getRequestId();
    }

    private void waitBeforeRetry(int attempt) throws InterruptedException {
        if (attempt < MAX_RETRY_COUNT) {
            Thread.sleep(500L * attempt);
        }
    }

    private void saveStatus(FeishuDirectorySyncStatusRespVo status) {
        redisUtils.set(String.format(RedisKeyConstant.FEISHU_DIRECTORY_SYNC_STATUS_KEY, status.getCorporateId()),
                JsonUtils.toJson(status), STATUS_EXPIRE_SECONDS);
    }

    private FeishuDirectorySyncStatusRespVo createRunningStatus(Long corporateId, String taskId) {
        FeishuDirectorySyncStatusRespVo status = new FeishuDirectorySyncStatusRespVo();
        status.setTaskId(taskId);
        status.setCorporateId(corporateId);
        status.setStatus("RUNNING");
        status.setMessage("飞书通讯录全量同步任务执行中");
        status.setStartTime(LocalDateTime.now().format(TIME_FORMATTER));
        return status;
    }

    /**
     * 飞书客户端及当前公司的租户令牌请求配置。
     */
    private static class FeishuClientContext {
        private final Client client;
        private final RequestOptions requestOptions;

        private FeishuClientContext(Client client, RequestOptions requestOptions) {
            this.client = client;
            this.requestOptions = requestOptions;
        }

        private Client getClient() {
            return client;
        }

        private RequestOptions getRequestOptions() {
            return requestOptions;
        }
    }

    /**
     * 飞书不允许对超大部门递归查询时触发逐级查询。
     */
    private static class LargeDepartmentException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}

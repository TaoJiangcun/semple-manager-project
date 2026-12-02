package com.semple.manager.hotmaterialderive.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiser;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserCost;
import com.semple.manager.hotmaterialderive.bean.HotMaterialDeriveTask;
import com.semple.manager.hotmaterialderive.bean.HotMaterialDeriveTaskVideo;
import com.semple.manager.hotmaterialderive.bean.HotMaterialUploadVideoCost;
import com.semple.manager.hotmaterialderive.bean.vo.AdvCostDataVo;
import com.semple.manager.hotmaterialderive.exception.ServiceException;
import com.semple.manager.hotmaterialderive.mapper.AcctTypeInfoMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialAdvertiserCostMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialAdvertiserMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialDeriveTaskMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialDeriveTaskVideoMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialUploadVideoCostMapper;
import com.semple.manager.hotmaterialderive.req.vo.QueryTaskReqVo;
import com.semple.manager.hotmaterialderive.req.vo.SubmitDeriveTaskReqVo;
import com.semple.manager.hotmaterialderive.req.vo.TaskStatusContentReqVo;
import com.semple.manager.hotmaterialderive.req.vo.TaskStatusMsgReqVo;
import com.semple.manager.hotmaterialderive.req.vo.UploadMaterialReqVo;
import com.semple.manager.hotmaterialderive.req.vo.VideoMaterialReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.DeriveTaskRespVo;
import com.semple.manager.hotmaterialderive.resp.vo.TaskListRespVo;
import com.semple.manager.hotmaterialderive.service.HotMaterialAdvertiserCostService;
import com.semple.manager.hotmaterialderive.service.HotMaterialDeriveTaskService;
import com.semple.manager.hotmaterialderive.service.OceanAdService;
import com.semple.manager.hotmaterialderive.service.OceanMaterialService;
import com.semple.manager.hotmaterialderive.service.OceanQianchuanService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class HotMaterialDeriveTaskServiceImpl extends ServiceImpl<HotMaterialDeriveTaskMapper, HotMaterialDeriveTask> implements HotMaterialDeriveTaskService {

    @Autowired
    private HotMaterialDeriveTaskMapper hotMaterialDeriveTaskMapper;

    @Autowired
    private HotMaterialDeriveTaskVideoMapper hotMaterialDeriveTaskVideoMapper;


    @Autowired
    private HotMaterialAdvertiserCostMapper hotMaterialAdvertiserCostMapper;


    @Autowired
    private HotMaterialAdvertiserMapper hotMaterialAdvertiserMapper;

    @Autowired
    private RedisUtils redisUtils;


    @Autowired(required = false)
    private HttpServletRequest request;


    @Autowired
    private OceanMaterialService oceanMaterialService;


    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;

    @Autowired
    private HotMaterialAdvertiserCostService advertiserCostService;


    @Autowired
    private HotMaterialUploadVideoCostMapper hotMaterialUploadVideoCostMapper;

    private static final String TABLE_NAME = "hot_material_advertiser_cost";

    @Override
    public DeriveTaskRespVo findPage(QueryTaskReqVo reqVo, Long corporateId) {
        DeriveTaskRespVo result = new DeriveTaskRespVo();
        reqVo.setCorporateId(corporateId);
        Page<TaskListRespVo> resultPage = hotMaterialDeriveTaskMapper.findPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
        resultPage.getRecords().forEach(x -> {
            x.setTaskViddeos(hotMaterialDeriveTaskVideoMapper.queryList(x.getId()));
        });
        result.setSuccessCount(hotMaterialDeriveTaskMapper.getSuccessCount(corporateId));
        result.setFailCount(hotMaterialDeriveTaskMapper.getFailCount(corporateId));
        result.setPage(resultPage);
        return result;
    }

    @Override
    public int delete(List<Long> ids) {
        HotMaterialDeriveTaskVideo video = new HotMaterialDeriveTaskVideo();
        video.setDeleted(0);
        return hotMaterialDeriveTaskVideoMapper.update(video, new LambdaQueryWrapper<HotMaterialDeriveTaskVideo>().in(HotMaterialDeriveTaskVideo::getId, ids));
    }

    @Override
    public void submitDeriveTask(SubmitDeriveTaskReqVo reqVo,Long corporateId) {
        AdvCostDataVo cost = hotMaterialAdvertiserCostMapper.queryById(reqVo.getId(),TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
        if (cost == null) {
            throw new ServiceException(ExceptionEnum.PARAM_ERROR);
        }
        HotMaterialDeriveTask task = new HotMaterialDeriveTask();
        task.setMaterialId(cost.getMaterialId());
        task.setAdvertiserId(cost.getAdvertiserId());
        task.setAdvertiserName(cost.getAdvertiserName());
        task.setTaskStatus("PPOCESSING");
        task.setMaterialFileName(cost.getMaterialName());
        task.setCreateBy(request.getHeader("userId"));
        task.setCreateTime(new Date());
        task.setStrategies(JsonUtils.toJson(reqVo.getStrategies()));
        task.setExcludeStrategies(JsonUtils.toJson(reqVo.getExcludeStrategies()));
        task.setCorporateId(cost.getCorporateId());
        hotMaterialDeriveTaskMapper.insert(task);
        String accessTokenKey = null;
        switch (cost.getAcctType()) {
            case "ad":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, cost.getAgentId(), "*");
                break;
            case "xxl":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, cost.getAgentId(), "*");
                break;
            case "benditui":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, cost.getAgentId(), "*");
                break;
            case "qianchuan":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, cost.getAgentId(), "*");
                break;
            case "star":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, cost.getAgentId(), "*");
                break;
            default:
                log.info("账户分类：{} 不支持充值", cost.getAcctType());
                break;
        }
        List<String> accessTokens = redisUtils.scan(accessTokenKey, -1);
        if (CollectionUtils.isEmpty(accessTokens)) {
            log.error("获取到token为空，{}", JsonUtils.toJson(cost));
            return;
        }
        String atKey = accessTokens.stream()
                .filter(token -> {
                    String[] parts = token.split(":");
                    return parts.length > 4 && parts[4].length() > 6;
                })
                .findFirst()
                .orElse(null);
        String accessToken = redisUtils.hget(atKey, "accessToken");
        List<Long> materialIds = new ArrayList<>();
        Long materialId = Long.parseLong(task.getMaterialId().trim());
        materialIds.add(materialId);
        JSONArray taskResult = oceanMaterialService.submitTask(accessToken, Long.parseLong(cost.getAdvertiserId()), materialIds, reqVo.getStrategies(), reqVo.getExcludeStrategies());
        if (taskResult != null && taskResult.length() > 0) {
            for (int i = 0; i < taskResult.length(); i++) {
                JSONObject taskJson = taskResult.getJSONObject(i);
                if (materialId.longValue() == taskJson.getLong("material_id")) {
                    HotMaterialDeriveTask updateTask = new HotMaterialDeriveTask();
                    updateTask.setId(task.getId());
                    if (!taskJson.isNull("task_id")) {
                        updateTask.setTaskId(String.valueOf(taskJson.getLong("task_id")));
                    }
                    updateTask.setSubmitStatusCode(taskJson.getLong("status_code"));
                    updateTask.setSubmitStatusMessage(taskJson.getString("status_message"));
                    if (taskJson.getLong("status_code") != 0L) {
                        updateTask.setTaskStatus("FAILED");
                        updateTask.setStatusCode(String.valueOf(taskJson.getLong("status_code")));
                        updateTask.setStatusMessage(taskJson.getString("status_message"));
                    }
                    hotMaterialDeriveTaskMapper.updateById(updateTask);
                    return;
                }
            }
        } else {
            HotMaterialDeriveTask updateTask = new HotMaterialDeriveTask();
            updateTask.setId(task.getId());
            updateTask.setSubmitStatusCode(40000L);
            updateTask.setSubmitStatusMessage("接口异常");
            hotMaterialDeriveTaskMapper.updateById(updateTask);
        }
    }

    @Override
    public void taskStatusMsg(JSONObject contentJson, String messageId) {
        //判断消息是否已处理
        HotMaterialDeriveTask hotMaterialDeriveTask = hotMaterialDeriveTaskMapper.selectList(new LambdaQueryWrapper<HotMaterialDeriveTask>().eq(HotMaterialDeriveTask::getTaskId, contentJson.getLong("task_id"))).get(0);
        HotMaterialDeriveTask updateTask = new HotMaterialDeriveTask();
        updateTask.setId(hotMaterialDeriveTask.getId());
        HotMaterialAdvertiser hotMaterialAdvertiser = hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>().eq(HotMaterialAdvertiser::getAdvertiserId, String.valueOf(contentJson.getLong("advertiser_id")))).get(0);
        String accessTokenKey = null;
        switch (hotMaterialAdvertiser.getAcctType()) {
            case "ad":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                break;
            case "xxl":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                break;
            case "benditui":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                break;
            case "qianchuan":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                break;
            case "star":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                break;
            default:
                log.info("账户分类：{} 不支持充值", hotMaterialAdvertiser.getAcctType());
                break;
        }
        List<String> accessTokens = redisUtils.scan(accessTokenKey, -1);
        if (CollectionUtils.isEmpty(accessTokens)) {
            log.error("获取到token为空，{}", JsonUtils.toJson(hotMaterialAdvertiser));
            return;
        }
        String atKey = accessTokens.stream()
                .filter(token -> {
                    String[] parts = token.split(":");
                    return parts.length > 4 && parts[4].length() > 6;
                })
                .findFirst()
                .orElse(null);
        String accessToken = redisUtils.hget(atKey, "accessToken");
        List<Long> taskId = new ArrayList<>();
        taskId.add(contentJson.getLong("task_id"));
        JSONArray taskDetailJsonArray = oceanMaterialService.getTaskDetail(accessToken, Long.parseLong(hotMaterialDeriveTask.getAdvertiserId()), taskId, 1);
        if (taskDetailJsonArray != null && taskDetailJsonArray.length() > 0) {
            JSONObject taskDetailJson = taskDetailJsonArray.getJSONObject(0);
            updateTask.setTaskStatus(taskDetailJson.getString("status"));
            updateTask.setOriginMaterialId(taskDetailJson.getLong("origin_material_id"));
            if (!taskDetailJson.isNull("status_code")) {
                updateTask.setStatusCode(String.valueOf(taskDetailJson.getLong("status_code")));
            }
            if (!taskDetailJson.isNull("status_message")) {
                updateTask.setStatusMessage(String.valueOf(taskDetailJson.getString("status_message")));
            }
        }
        switch (contentJson.getString("status")) {
            case "SUCCESS":
            case "PART_SUCCESS":
                if (taskDetailJsonArray != null && taskDetailJsonArray.length() > 0) {
                    JSONObject taskDetailJson = taskDetailJsonArray.getJSONObject(0);
                    if(!taskDetailJson.isNull("derive_materials")) {
                        JSONArray deriveMaterials = taskDetailJson.getJSONArray("derive_materials");
                        Long originMaterialId = taskDetailJson.getLong("origin_material_id");
                        List<HotMaterialAdvertiserCost> advertiserCosts = hotMaterialAdvertiserCostMapper.selectByMaterialId(String.valueOf(originMaterialId),TABLE_NAME.concat("_").concat(String.valueOf(hotMaterialDeriveTask.getCorporateId())));
                        HotMaterialAdvertiserCost oldHotMaterialAdvertiserCost = null;
                        if (!CollectionUtils.isEmpty(advertiserCosts)) {
                            oldHotMaterialAdvertiserCost = advertiserCosts.get(0);
                        }
                        List<HotMaterialDeriveTaskVideo> materialVideo = new ArrayList<>();
                        List<String> videoIds = new ArrayList<>();
                        for (int i = 0; i < deriveMaterials.length(); i++) {
                            JSONObject videoMaterial = deriveMaterials.getJSONObject(i);
                            JSONObject strategeJson = videoMaterial.getJSONObject("strategy_detail");
                            HotMaterialDeriveTaskVideo video = new HotMaterialDeriveTaskVideo();
                            video.setHotMaterialId(hotMaterialDeriveTask.getId());
                            video.setVideoId(videoMaterial.getString("video_id"));
                            video.setVideoUrl(videoMaterial.getString("video_url"));
                            video.setTitle(videoMaterial.getString("title"));
                            video.setStrategy(strategeJson.getString("strategy"));
                            video.setStrategyName(strategeJson.getString("strategy_name"));
                            if (oldHotMaterialAdvertiserCost != null) {
                                video.setPosterUrl(oldHotMaterialAdvertiserCost.getPosterUrl());
                            }
                            video.setStrategyDescription(strategeJson.getString("strategy_description"));
                            JSONArray applyTimeJSONArray = strategeJson.getJSONArray("apply_times");
                            List<Map<String, Integer>> applyTimeList = new ArrayList<>();
                            for (int j = 0; j < applyTimeJSONArray.length(); j++) {
                                JSONObject applyTimeJson = applyTimeJSONArray.getJSONObject(j);
                                Map<String, Integer> applyTime = new HashMap<>();
                                applyTime.put("start_time", applyTimeJson.getInt("start_time"));
                                applyTime.put("end_time", applyTimeJson.getInt("end_time"));
                                applyTimeList.add(applyTime);
                            }
                            video.setApplyTimes(JsonUtils.toJson(applyTimeList));
                            videoIds.add(videoMaterial.getString("video_id"));
                            materialVideo.add(video);
                        }
                        if (!CollectionUtils.isEmpty(materialVideo)) {
                            hotMaterialDeriveTaskVideoMapper.batchInsert(materialVideo);
                        }
                    }
                }
                break;
            case "FAIL":
                break;
            default:
                log.error("任务状态未知，请检查！");
                break;
        }
        hotMaterialDeriveTaskMapper.updateById(updateTask);
        redisUtils.setObjex(RedisKeyConstant.HOT_MATERIAL_DERIVE_TASK_MSG_KEY, messageId, 60 * 60 * 2);
    }


    @Override
    public void batchUpload(List<UploadMaterialReqVo> list) {
        for (UploadMaterialReqVo uploadMaterialReqVo : list) {
            HotMaterialAdvertiser hotMaterialAdvertiser = hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>().eq(HotMaterialAdvertiser::getAdvertiserId, uploadMaterialReqVo.getAdvertiserId())).get(0);
            String accessTokenKey = null;
            switch (hotMaterialAdvertiser.getAcctType()) {
                case "ad":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                    break;
                case "xxl":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                    break;
                case "benditui":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                    break;
                case "qianchuan":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                    break;
                case "star":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                    break;
                default:
                    log.info("账户分类：{} 不支持充值", hotMaterialAdvertiser.getAcctType());
                    break;
            }
            List<String> accessTokens = redisUtils.scan(accessTokenKey, -1);
            if (CollectionUtils.isEmpty(accessTokens)) {
                log.error("获取到token为空，{}", JsonUtils.toJson(hotMaterialAdvertiser));
                return;
            }
            String atKey = accessTokens.stream()
                    .filter(token -> {
                        String[] parts = token.split(":");
                        return parts.length > 4 && parts[4].length() > 6;
                    })
                    .findFirst()
                    .orElse(null);
            String accessToken = redisUtils.hget(atKey, "accessToken");
            JSONObject resultJson = oceanMaterialService.uploadVideo(accessToken, Long.parseLong(uploadMaterialReqVo.getAdvertiserId()), uploadMaterialReqVo.getVideoIds());
            log.info("上传视频结果：{}", JsonUtils.toJson(resultJson));
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                log.error("睡眠被打断！");
            }
        }
    }


    @Override
    public void upload(UploadMaterialReqVo reqVo) {
        HotMaterialAdvertiser hotMaterialAdvertiser = hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>().eq(HotMaterialAdvertiser::getAdvertiserId, reqVo.getAdvertiserId())).get(0);
        String accessTokenKey = null;
        Long acctTypeId = null;
        switch (hotMaterialAdvertiser.getAcctType()) {
            case "ad":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                acctTypeId = acctTypeInfoMapper.getAcctTypeId(hotMaterialAdvertiser.getAgentId(),"巨量广告");
                break;
            case "xxl":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                acctTypeId = acctTypeInfoMapper.getAcctTypeId(hotMaterialAdvertiser.getAgentId(),"信息流");
                break;
            case "benditui":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                acctTypeId = acctTypeInfoMapper.getAcctTypeId(hotMaterialAdvertiser.getAgentId(),"本地推");
                break;
            case "qianchuan":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                acctTypeId = acctTypeInfoMapper.getAcctTypeId(hotMaterialAdvertiser.getAgentId(),"巨量千川");
                break;
            case "star":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, hotMaterialAdvertiser.getAgentId(), "*");
                acctTypeId = acctTypeInfoMapper.getAcctTypeId(hotMaterialAdvertiser.getAgentId(),"巨量星图");
                break;
            default:
                log.info("账户分类：{} 不支持充值", hotMaterialAdvertiser.getAcctType());
                acctTypeId=1L;
                break;
        }
        List<String> accessTokens = redisUtils.scan(accessTokenKey, -1);
        if (CollectionUtils.isEmpty(accessTokens)) {
            log.error("获取到token为空，{}", JsonUtils.toJson(hotMaterialAdvertiser));
            return;
        }
        String accessToken = redisUtils.hget(accessTokens.get(0), "accessToken");
        JSONObject resultJson = oceanMaterialService.uploadVideo(accessToken, Long.parseLong(reqVo.getAdvertiserId()), reqVo.getVideoIds());
        log.info("上传视频结果：{}", JsonUtils.toJson(resultJson));
        if(resultJson!=null){
            JSONArray resultArray = resultJson.getJSONArray("results");
            List<HotMaterialUploadVideoCost> materialVideo = new ArrayList<>();
            for (int i = 0; i < resultArray.length(); i++){
                JSONObject resultJsonObject = resultArray.getJSONObject(i);
                HotMaterialUploadVideoCost uploadVideoCost = new HotMaterialUploadVideoCost();
                JSONObject materialInfoJson = resultJsonObject.getJSONObject("material_info");
                uploadVideoCost.setAdvertiserId(reqVo.getAdvertiserId());
                uploadVideoCost.setAdvertiserName(hotMaterialAdvertiser.getAdvertiserName());
                uploadVideoCost.setVideoId(materialInfoJson.getString("video_id"));
                uploadVideoCost.setMaterialId(String.valueOf(materialInfoJson.getLong("material_id")));
                uploadVideoCost.setFileName(materialInfoJson.getString("file_name"));
                uploadVideoCost.setPosterUrl(materialInfoJson.getString("cover_url"));
                uploadVideoCost.setVideoUrl(materialInfoJson.getString("video_url"));
                uploadVideoCost.setVideoType("1");
                uploadVideoCost.setAgentId(hotMaterialAdvertiser.getAgentId());
                uploadVideoCost.setAcctTypeId(acctTypeId);
                uploadVideoCost.setCost(BigDecimal.ZERO);
                uploadVideoCost.setRoi(BigDecimal.ZERO);
                uploadVideoCost.setStatCost(BigDecimal.ZERO);
                uploadVideoCost.setAcctType(hotMaterialAdvertiser.getAcctType());
                uploadVideoCost.setCorporateId(hotMaterialAdvertiser.getCorporateId());
                uploadVideoCost.setCreateBy("1");
                materialVideo.add(uploadVideoCost);
            }
            if(!CollectionUtils.isEmpty(materialVideo)){
                hotMaterialUploadVideoCostMapper.batchInsert(materialVideo);
                //同步千川消耗数据
                ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synUploadQianchuanAdvertiserCost(hotMaterialAdvertiser.getCorporateId()));
                //同步ad消耗数据
                ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synUploadAdAdvertiserCost(hotMaterialAdvertiser.getCorporateId()));
            }
        }
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            log.error("睡眠被打断！");
        }
    }

}

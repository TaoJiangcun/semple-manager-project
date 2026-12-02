package com.semple.manager.out.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.out.service.OceanMaterialApiService;
import com.semple.manager.out.vo.resp.AuditResultRespVo;
import com.semple.manager.out.vo.resp.GetAuditResultRespVo;
import com.semple.manager.out.vo.resp.OpeanMaterialAuditResutRespVo;
import com.semple.manager.out.vo.resp.OpenMaterialAuditRespVo;
import com.semple.manager.out.vo.resp.UploadVideoMaterialRespVo;
import com.semple.manager.out.vo.resp.VideoInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class OceanMaterialApiServiceImpl implements OceanMaterialApiService {



    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private BaseConfig baseConfig;
    @Override
    public UploadVideoMaterialRespVo uploadVideoMaterial(Long acctId,Long agentId, String videoUrl,String authOwner, String platform, String videoFileName) {
        String accessTokenKey = null;
        switch (platform) {
            case "巨量广告":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            case "信息流":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            case "本地推":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            case "巨量千川":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            case "巨量星图":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            default:
                log.info("账户分类：{} 不支持充值", platform);
                break;
        }
        if(!redisUtils.exists(accessTokenKey)){
            log.error("上传收发视频素材未获取到token:{}", accessTokenKey);
        }
        String accessToken = redisUtils.hget(accessTokenKey,"accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("agent_id", acctId);
        data.put("upload_type", BaseConstant.UPLOAD_TYPE_URL);
        data.put("file_name", videoFileName);
        data.put("video_url", videoUrl);
        data.put("is_aigc", Boolean.FALSE);
        data.put("is_need_auth", Boolean.TRUE);
        try{
           String result =  HttpClientUtils.doPostForm(baseConfig.getVideoMaterialUploadUrl,data, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.getString("request_id");
            UploadVideoMaterialRespVo uploadVideoMaterialRespVo = new UploadVideoMaterialRespVo();
            uploadVideoMaterialRespVo.setCode(code);
            uploadVideoMaterialRespVo.setMessage(message);
            if(code == 0){
                VideoInfoRespVo videoInfoRespVo = new VideoInfoRespVo();
                JSONObject dataJson =  resultJson.getJSONObject("data");
                JSONObject videoInfoJson =  dataJson.getJSONObject("video_info");
                videoInfoRespVo.setVideoId(videoInfoJson.getString("video_id"));
                videoInfoRespVo.setVideoSignature(videoInfoJson.getString("video_signature"));
                videoInfoRespVo.setVideoUrl(videoInfoJson.getString("video_url"));
                videoInfoRespVo.setMaterialId(String.valueOf(videoInfoJson.getLong("material_id")));
                videoInfoRespVo.setDuration(videoInfoJson.getDouble("duration"));
                videoInfoRespVo.setHeight(videoInfoJson.getLong("height"));
                videoInfoRespVo.setSize(videoInfoJson.getLong("size"));
                videoInfoRespVo.setWidth(videoInfoJson.getLong("width"));
                uploadVideoMaterialRespVo.setVideoInfo(videoInfoRespVo);
            }else{
                log.error("上传视频素材失败，code: {}, message: {}, requestId: {}", code, message, requestId);
            }
            return uploadVideoMaterialRespVo;
        }catch (Exception e){
            log.error("上传视频素材异常，异常信息为{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }

    @Override
    public OpenMaterialAuditRespVo openMaterialAudit(Long advertierId, Long agentId, String authOwner, String platform, String videoId,Long objectId) {
        String accessTokenKey = null;
        String business_type = null;
        switch (platform) {
            case "巨量广告":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                business_type ="AD";
                break;
            case "信息流":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                business_type ="AD";
                break;
            case "本地推":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                business_type ="LOCAL_LIFE";
                break;
            case "巨量千川":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, authOwner);
                business_type ="AD";
                break;
            case "巨量星图":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                business_type ="AD";
                break;
            default:
                log.info("账户分类：{} 不支持充值", platform);
                break;
        }
        if(!redisUtils.exists(accessTokenKey)){
            log.error("上传收发视频素材未获取到token:{}", accessTokenKey);
        }
        String accessToken = redisUtils.hget(accessTokenKey,"accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        Map<String, Object> data = new HashMap<>();
        data.put("account_id", advertierId);
        data.put("business_type", business_type);
        data.put("type", "VIDEO");
        data.put("data", videoId);
        data.put("msg_type", "SEND");
        try{
            String result =  HttpClientUtils.doPost(baseConfig.getOpenMaterialAuditUrl, JsonUtils.toJson(data), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.getString("request_id");
            OpenMaterialAuditRespVo openMaterialAuditRespVo = new OpenMaterialAuditRespVo();
            openMaterialAuditRespVo.setCode(code);
            openMaterialAuditRespVo.setMessage(message);
            if(code == 0){
                OpeanMaterialAuditResutRespVo opeanMaterialAuditResutRespVo = new OpeanMaterialAuditResutRespVo();
                JSONObject dataJson =  resultJson.getJSONObject("data");
                opeanMaterialAuditResutRespVo.setIsSuccess(dataJson.getBoolean("result"));
                opeanMaterialAuditResutRespVo.setTaskId(dataJson.getLong("task_id"));
                opeanMaterialAuditResutRespVo.setObjectId(dataJson.getLong("object_id"));
                openMaterialAuditRespVo.setData(opeanMaterialAuditResutRespVo);
            }else{
                log.error("营销素材预审失败，code: {}, message: {}, requestId: {}", code, message, requestId);
            }
            return openMaterialAuditRespVo;
        }catch (Exception e){
            log.error("上传视频素材异常，异常信息为{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }


    @Override
    public GetAuditResultRespVo getAuditResult(Long advertierId, Long agentId, String authOwner, String platform, Long objectId) {
        String accessTokenKey = null;
        switch (platform) {
            case "巨量广告":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            case "信息流":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            case "本地推":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            case "巨量千川":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            case "巨量星图":
                accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, authOwner);
                break;
            default:
                log.info("账户分类：{} 不支持充值", platform);
                break;
        }
        if(!redisUtils.exists(accessTokenKey)){
            log.error("上传收发视频素材未获取到token:{}", accessTokenKey);
            return null;
        }
        String accessToken = redisUtils.hget(accessTokenKey,"accessToken");
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> data = new HashMap<>();
        data.put("account_id", advertierId);
        data.put("object_id", objectId);
        try{
            String result =  HttpClientUtils.doGet(baseConfig.getAuditResultUrl+"?account_id="+advertierId+"&object_id="+objectId, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            String requestId = resultJson.getString("request_id");
            GetAuditResultRespVo getAuditResultRespVo = new GetAuditResultRespVo();
            getAuditResultRespVo.setCode(code);
            getAuditResultRespVo.setMessage(message);
            if(code == 0){
                AuditResultRespVo auditResultRespVo = new AuditResultRespVo();
                JSONObject dataJson =  resultJson.getJSONObject("data");
                auditResultRespVo.setStatus(dataJson.getString("status"));
                auditResultRespVo.setReasonText(dataJson.getString("reason_text"));
                getAuditResultRespVo.setData(auditResultRespVo);
            }else {
                log.error("获取营销素材审核结果失败，code: {}, message: {}, requestId: {}", code, message, requestId);
            }
            return getAuditResultRespVo;
        }catch (Exception e){
            log.error("获取营销素材审核结果异常，异常信息为{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }
}

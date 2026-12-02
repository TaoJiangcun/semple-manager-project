package com.semple.manager.out.service.feishu.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.config.FeishuConfig;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.LianshanTosService;
import com.semple.manager.out.service.feishu.FeishuApprovalService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.out.vo.req.GetApprovalInstanceStatusReqVo;
import com.semple.manager.out.vo.resp.FeishuApprovalFileUploadRespVo;
import com.semple.manager.out.vo.resp.FeishuApprovalInstanceRespVo;
import com.semple.manager.out.vo.resp.FeishuApprovalsRespVo;
import com.semple.manager.out.vo.resp.GetApprovalInstanceStatusRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * packageName com.semple.manager.common.service.feishu.impl
 *
 * @author feilong
 * @version JDK 8
 * @className FeishuApprovalServiceImpl
 * @date 2024/8/2
 * @description 审批服务实现
 */
@Slf4j
@Service
public class FeishuApprovalServiceImpl implements FeishuApprovalService {

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private LianshanTosService lianshanTosService;

    @Override
    public FeishuApprovalsRespVo getApprovals(String tenantAccessToken, String approvalCode) {
        try {
            String url = String.format(feishuConfig.getApprovalsUrl,approvalCode);
            Map<String, String> headers =new HashMap<>();
            headers.put("Authorization","Bearer "+tenantAccessToken);
            String resultStr = HttpClientUtils.doGet(url,headers);
            JSONObject resultJson = new JSONObject(resultStr);
            if (resultJson.has("code") && resultJson.getInt("code") == 0){
                JSONObject dataJson =  resultJson.getJSONObject("data");
                FeishuApprovalsRespVo feishuApprovalsRespVo =  new FeishuApprovalsRespVo();
                feishuApprovalsRespVo.setApprovalName(dataJson.getString("approval_name"));
                feishuApprovalsRespVo.setForm(dataJson.getString("form"));
                feishuApprovalsRespVo.setStatus(dataJson.getString("status"));
                if (dataJson.has("node_list")){
                    feishuApprovalsRespVo.setNodeList(dataJson.getJSONArray("node_list"));
                }
                if (dataJson.has("viewers")){
                    feishuApprovalsRespVo.setViewers(dataJson.getJSONArray("viewers"));
                }
                return feishuApprovalsRespVo;
            }
            log.error("获取审批信息失败,{}",resultStr);
        } catch (IOException e) {
            log.error("获取审批信息失败,{}",e.getMessage());
        }
        return null;
    }

    @Override
    public String createApprovalInstances(CreateApprovalInstancesReqVo createApprovalInstancesReqVo) {
        Map<String, String> headers =new HashMap<>();
        headers.put("Authorization","Bearer "+createApprovalInstancesReqVo.getTenantAccessToken());
        Map<String, String> body =new HashMap<>();
        body.put("approval_code",createApprovalInstancesReqVo.getApprovalCode());
        body.put("open_id",createApprovalInstancesReqVo.getCreateUserId());
        body.put("form",createApprovalInstancesReqVo.getFrom());
        try {
            String resultStr = HttpClientUtils.doPost(feishuConfig.getCreateApprovalInstancesUrl, JsonUtils.toJson(body),headers);
            JSONObject resultJson = new JSONObject(resultStr);
            if (resultJson.has("code") && resultJson.getInt("code") == 0){
                return resultJson.getJSONObject("data").getString("instance_code");
            }
            log.error("创建审批实例失败,{}",resultStr);
        } catch (IOException e) {
            log.error("创建审批实例失败,{}",e.toString());
        }
        return "";
    }

    @Override
    public Integer subscribeApproval(String tenantAccessToken, String approvalCode) {
        String url = String.format(feishuConfig.getSubscribeApprovalUrl,approvalCode);
        Map<String, String> headers =new HashMap<>();
        headers.put("Authorization","Bearer "+tenantAccessToken);
        try {
            String resultStr = HttpClientUtils.doPost(url,"",headers);
            JSONObject resultJson = new JSONObject(resultStr);
            if (resultJson.has("code") && resultJson.getInt("code") == 0){
                return 0;
            }
            // 判断是否已订阅
            if (resultJson.has("code") && resultJson.getInt("code") == 1390007 && resultJson.getString("msg").equals("subscription existed")){
                return 0;
            }
            log.error("订阅审批失败,{}",resultStr);
        } catch (IOException e) {
            log.error("订阅审批失败,{}",e.toString());
        }
        return -1;
    }

    @Override
    public Integer unsubscribeApproval(String tenantAccessToken, String approvalCode) {
        String url = String.format(feishuConfig.getUnsubscribeApprovalUrl,approvalCode);
        Map<String, String> headers =new HashMap<>();
        headers.put("Authorization","Bearer "+tenantAccessToken);
        try {
            String resultStr = HttpClientUtils.doPost(url,"",headers);
            JSONObject resultJson = new JSONObject(resultStr);
            if (resultJson.has("code") && (resultJson.getInt("code") == 0 || resultJson.getInt("code") == 60008)){
                // 取消成功或订阅不存在都为成功
                return 0;
            }
            log.error("取消订阅审批失败,{}",resultStr);
        } catch (IOException e) {
            log.error("取消订阅审批失败,{}",e.toString());
        }
        return -1;
    }

    @Override
    public FeishuApprovalFileUploadRespVo upload(Long corporateId, MultipartFile file) {

        // MultipartFile 的底层临时文件由 Tomcat 在请求结束时清理。先复制到内存，
        // 避免并行上传任务在请求结束后再读取已被清理的临时文件。
        final MultipartFile uploadFile;
        try {
            uploadFile = new InMemoryMultipartFile(file.getName(), file.getOriginalFilename(), file.getContentType(), file.getBytes());
        } catch (IOException e) {
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "读取上传文件失败");
        }

        // 上传文件到飞书
        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
            try {
                return uploadFileToFeishu(corporateId, uploadFile);
            } catch (Exception e) {
                log.error("上传文件到飞书失败",e);
                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"上传文件到飞书失败");
            }
        });
        // 上传文件到自己系统
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
            try {
                String fileName = uploadFile.getOriginalFilename().substring(0,uploadFile.getOriginalFilename().lastIndexOf("."));
                Map<String, String> stringStringMap = lianshanTosService.fileUpload(uploadFile, new Date().toString());
               log.info("上传文件到自己系统成功,{}",stringStringMap);
               return stringStringMap.get(fileName);
            } catch (Exception e) {
                log.error("上传文件到自己失败",e);
                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"上传文件失败");
            }
        });
        String code= future.join();
        String url = future1.join();
        FeishuApprovalFileUploadRespVo feishuApprovalFileUploadRespVo = new FeishuApprovalFileUploadRespVo();
        feishuApprovalFileUploadRespVo.setCode(code);
        feishuApprovalFileUploadRespVo.setUrl(url);
        return feishuApprovalFileUploadRespVo;
    }

    /**
     * Upload local file to Feishu
     * @param corporateId Corporate ID
     * @param file Local file to upload
     * @return Feishu file code
     */
    public String uploadFileToFeishu(Long corporateId, MultipartFile file) {
        log.info("开始上传文件到飞书");
        String tenantAccessToken =redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY,corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)){
            throw new OutServiceException(ExceptionEnum.FEISHU_TENANT_ACCESS_TOKEN_ERROR);
        }
        
        Map<String,String> headers = new HashMap<>();
        headers.put("Authorization","Bearer "+tenantAccessToken);
        Map<String,Object> data = new HashMap<>();
        File tmp = null;
        
        try {
            tmp = new File("temp", file.getOriginalFilename());
            FileUtils.copyInputStreamToFile(file.getInputStream(), tmp);
            data.put("name", file.getOriginalFilename());
            data.put("type","attachment");
            data.put("content", tmp);
            
            String resultStr = HttpClientUtils.doPostForm(feishuConfig.getApprovalFileUploadUrl, data, headers);
            JSONObject resultJson = new JSONObject(resultStr);
            
            if (!resultJson.has("code") || resultJson.getInt("code") != 0){
                log.error("上传文件失败,{}",resultStr);
                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"上传文件到飞书失败");
            }
            
            String fileCode = resultJson.getJSONObject("data").getString("code");
            log.info("上传飞书结束, code={}", fileCode);
            return fileCode;
        } catch (Exception e) {
            log.error("上传文件到飞书失败", e);
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"上传文件到飞书失败");
        } finally {
            // Clean up temporary file
            if (tmp != null && tmp.exists()) {
                boolean deleted = tmp.delete();
                if (!deleted) {
                    log.warn("Failed to delete temporary file: {}", tmp.getPath());
                }
            }
        }
    }

    private static class InMemoryMultipartFile implements MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        private InMemoryMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content;
        }

        @Override public String getName() { return name; }
        @Override public String getOriginalFilename() { return originalFilename; }
        @Override public String getContentType() { return contentType; }
        @Override public boolean isEmpty() { return content.length == 0; }
        @Override public long getSize() { return content.length; }
        @Override public byte[] getBytes() { return content.clone(); }
        @Override public InputStream getInputStream() { return new ByteArrayInputStream(content); }
        @Override public void transferTo(File dest) throws IOException { FileUtils.writeByteArrayToFile(dest, content); }
    }


    @Override
    public List<GetApprovalInstanceStatusRespVo> getApprovalInstanceStatus(List<GetApprovalInstanceStatusReqVo> list) {
        List<GetApprovalInstanceStatusRespVo> instanceStatusList = new ArrayList<>(list.size());
        for(GetApprovalInstanceStatusReqVo  reqVo:list){
            FeishuApprovalInstanceRespVo feishuApprovalInstanceRespVo = getApprovalInstance(reqVo.getTenantAccessToken(),reqVo.getApprovalCode());
            GetApprovalInstanceStatusRespVo getApprovalInstanceStatusRespVo = new GetApprovalInstanceStatusRespVo();
            getApprovalInstanceStatusRespVo.setId(reqVo.getId());
            getApprovalInstanceStatusRespVo.setFeishuAppravleStatus(feishuApprovalInstanceRespVo.getStatus());
            getApprovalInstanceStatusRespVo.setType(reqVo.getType());
            getApprovalInstanceStatusRespVo.setApprovalCode(reqVo.getApprovalCode());
            instanceStatusList.add(getApprovalInstanceStatusRespVo);
        }
        return instanceStatusList;
    }

    @Override
    public FeishuApprovalInstanceRespVo getApprovalInstance(String tenantAccessToken, String approvalCode) {
        String url = String.format(feishuConfig.getApprovalInstanceUrl,approvalCode);
        Map<String, String> headers =new HashMap<>();
        headers.put("Authorization","Bearer "+tenantAccessToken);
        FeishuApprovalInstanceRespVo feishuApprovalInstanceRespVo = null;
        try {
            String resultStr = HttpClientUtils.doGet(url,headers);
            log.info("返回结果：{}",resultStr);
            JSONObject resultJson = new JSONObject(resultStr);
            if (resultJson.has("code") && resultJson.getInt("code") == 0){
                feishuApprovalInstanceRespVo = new FeishuApprovalInstanceRespVo();
                JSONObject dataJson = resultJson.getJSONObject("data");
                feishuApprovalInstanceRespVo.setApprovalName(dataJson.getString("approval_name"));
                feishuApprovalInstanceRespVo.setStatus(dataJson.getString("status"));
                feishuApprovalInstanceRespVo.setForm(dataJson.getString("form"));
                feishuApprovalInstanceRespVo.setOpenId(dataJson.getString("open_id"));
                feishuApprovalInstanceRespVo.setStartTime(dataJson.getString("start_time"));
            }else {
                log.error("获取审批详情失败,{}", resultStr);
            }
        } catch (Exception e) {
            log.error("获取审批详情失败,{}", ExceptionUtils.getStackTrace(e));
        }
        return feishuApprovalInstanceRespVo;
    }
}

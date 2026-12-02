package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.VideoMaterialAuditFile;
import com.semple.manager.base.bean.ocean.VideoMaterialAuditTask;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AcctTypeInfoMapper;
import com.semple.manager.base.mapper.ocean.VideoMaterialAuditFileMapper;
import com.semple.manager.base.mapper.ocean.VideoMaterialAuditTaskMapper;
import com.semple.manager.base.service.ocean.OneStopAuthInfoService;
import com.semple.manager.base.service.ocean.VideoMaterialAuditService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.base.vo.resp.MaterialAuditTaskRespVo;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.base.vo.resp.VideoMaterialAuditRespVo;
import com.semple.manager.feign.out.OceanMaterialFeginService;
import com.semple.manager.out.vo.resp.AuditResultRespVo;
import com.semple.manager.out.vo.resp.GetAuditResultRespVo;
import com.semple.manager.out.vo.resp.OpeanMaterialAuditResutRespVo;
import com.semple.manager.out.vo.resp.OpenMaterialAuditRespVo;
import com.semple.manager.out.vo.resp.UploadVideoMaterialRespVo;
import com.semple.manager.out.vo.resp.VideoInfoRespVo;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import com.semple.manager.utils.util.ThreadPoolUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;


@Service
@Slf4j
public class VideoMaterialAuditServiceImpl implements VideoMaterialAuditService {


    @Autowired
    private OceanMaterialFeginService oceanMaterialFeginService;


    @Autowired
    private VideoMaterialAuditFileMapper videoMaterialAuditFileMapper;


    @Autowired
    private VideoMaterialAuditTaskMapper videoMaterialAuditTaskMapper;


    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;


    @Autowired
    private OneStopAuthInfoService oneStopAuthInfoService;


    @Override
    public Integer upload(Long corporateId, String userId, Long agentId, Long acctTypeId, String url,String posterUrl,String fileName) {
        List<Long> acctTypeIds = new ArrayList<>();
        acctTypeIds.add(acctTypeId);
        List<AcctTypeInfoRespVo> acctTypeInfoRespVos = acctTypeInfoMapper.queryByIds(acctTypeIds);
        if (CollectionUtils.isEmpty(acctTypeInfoRespVos)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取账户类型信息失败");
        }
        AcctTypeInfoRespVo acctTypeInfoRespVo = acctTypeInfoRespVos.get(0);
        String acctTypeClassName = acctTypeInfoRespVo.getAcctTypeClassName();
        String agentTypeOcean = null;
        if (acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流")
                || acctTypeClassName.equals("本地推") || acctTypeClassName.equals("巨量星图")) {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
        } else if (acctTypeClassName.equals("巨量千川")) {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
        } else {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
        }
        List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVos = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentId, agentTypeOcean);
        if (CollectionUtils.isEmpty(oneStopAuthInfoRespVos)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取授权人信息失败");
        }
        String authOwner = oneStopAuthInfoRespVos.get(0).getAccountOwnerId();

        // 调用巨量上传自产首发素材至方舟接口
        Result<UploadVideoMaterialRespVo> uploadVideoMaterialResult = oceanMaterialFeginService.uploadVideoMaterial(Long.parseLong(acctTypeInfoRespVo.getAcctId()), agentId, url, authOwner, acctTypeClassName, fileName);
        if (!uploadVideoMaterialResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) ||
                (uploadVideoMaterialResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && uploadVideoMaterialResult.getData() == null)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "上传素材异常");
        }
        if (uploadVideoMaterialResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) &&
                uploadVideoMaterialResult.getData() != null &&
                uploadVideoMaterialResult.getData().getCode() != 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "上传素材失败，返回信息：" + uploadVideoMaterialResult.getData().getMessage());
        }
        VideoInfoRespVo videoInfoRespVo = uploadVideoMaterialResult.getData().getVideoInfo();
        try {
            VideoMaterialAuditFile videoMaterialAuditFile = new VideoMaterialAuditFile();
            videoMaterialAuditFile.setAgentId(agentId);
            videoMaterialAuditFile.setAgentName(acctTypeInfoRespVo.getAgentName());
            videoMaterialAuditFile.setAcctTypeId(acctTypeId);
            videoMaterialAuditFile.setCorporateId(corporateId);
            videoMaterialAuditFile.setVideoId(videoInfoRespVo.getVideoId());
            videoMaterialAuditFile.setVideoName(fileName);
            videoMaterialAuditFile.setVideoUrl(videoInfoRespVo.getVideoUrl());
            videoMaterialAuditFile.setUrl(url);
            videoMaterialAuditFile.setPosterUrl(posterUrl);
            videoMaterialAuditFile.setUploader(userId);
            videoMaterialAuditFile.setUploadTime(LocalDateTime.now());
            videoMaterialAuditFile.setVideoFileUrl(url);
            videoMaterialAuditFile.setVideoId(videoInfoRespVo.getVideoId());
            videoMaterialAuditFile.setMaterialId(videoInfoRespVo.getMaterialId());
            videoMaterialAuditFile.setDeleted(1);
            videoMaterialAuditFile.setCreateTime(new Date());
            videoMaterialAuditFile.setCreateBy(userId);
            int i = videoMaterialAuditFileMapper.insert(videoMaterialAuditFile);
            return i;
        } catch (Exception e) {
            log.error("上传素材异常:{}", ExceptionUtils.getStackTrace(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Page<VideoMaterialAuditRespVo> queryMaterialList(Integer pageIndex, Integer pageSize, Long corporateId) {
        Page<VideoMaterialAuditRespVo> page = new Page<>(pageIndex, pageSize);
        Page<VideoMaterialAuditRespVo> resultPage = videoMaterialAuditFileMapper.queryMaterialList(page, corporateId);
        return resultPage;
    }

    @Override
    public Integer openMaterialAudit(Long id, String advertiserId, String advertiserSubject,String advertiserName,Long corporateId,String userId) {
        VideoMaterialAuditFile videoMaterialAuditFile = videoMaterialAuditFileMapper.selectById(id);
        if (videoMaterialAuditFile == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取素材信息失败");
        }
        List<Long> acctTypeIds = new ArrayList<>();
        acctTypeIds.add(videoMaterialAuditFile.getAcctTypeId());
        List<AcctTypeInfoRespVo> acctTypeInfoRespVos = acctTypeInfoMapper.queryByIds(acctTypeIds);
        if (CollectionUtils.isEmpty(acctTypeInfoRespVos)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取账户类型信息失败");
        }
        AcctTypeInfoRespVo acctTypeInfoRespVo = acctTypeInfoRespVos.get(0);
        String acctTypeClassName = acctTypeInfoRespVo.getAcctTypeClassName();
        String agentTypeOcean = null;
        if (acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流")
                || acctTypeClassName.equals("本地推") || acctTypeClassName.equals("巨量星图")) {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
        } else if (acctTypeClassName.equals("巨量千川")) {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
        } else {
            agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
        }
        List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVos = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(videoMaterialAuditFile.getAgentId(), agentTypeOcean);
        if (CollectionUtils.isEmpty(oneStopAuthInfoRespVos)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取授权人信息失败");
        }
        String authOwner = oneStopAuthInfoRespVos.get(0).getAccountOwnerId();
        Result<OpenMaterialAuditRespVo> openMaterialAuditResult =oceanMaterialFeginService.openMaterialAudit(Long.parseLong(advertiserId),videoMaterialAuditFile.getAgentId(),
                authOwner,acctTypeClassName,videoMaterialAuditFile.getVideoId(),null);
        if (!openMaterialAuditResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) ||
                (openMaterialAuditResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && openMaterialAuditResult.getData() == null)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "营销素材预审异常");
        }
        if (openMaterialAuditResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) &&
                openMaterialAuditResult.getData() != null &&
                openMaterialAuditResult.getData().getCode() != 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "营销素材预审失败，返回信息：" + openMaterialAuditResult.getData().getMessage());
        }
        if (openMaterialAuditResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) &&
                openMaterialAuditResult.getData() != null &&
                openMaterialAuditResult.getData().getCode() == 0&&!openMaterialAuditResult.getData().getData().getIsSuccess()) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "营销素材送审失败！");
        }
        OpeanMaterialAuditResutRespVo opeanMaterialAuditResutRespVo =openMaterialAuditResult.getData().getData();
        try {
            VideoMaterialAuditTask videoMaterialAuditTask = new VideoMaterialAuditTask();
            videoMaterialAuditTask.setAuditFileId(id);
            videoMaterialAuditTask.setTaskId(opeanMaterialAuditResutRespVo.getTaskId());
            videoMaterialAuditTask.setVideoName(videoMaterialAuditFile.getVideoName());
            videoMaterialAuditTask.setVideoId(videoMaterialAuditFile.getVideoId());
            videoMaterialAuditTask.setAdvertiserId(Long.parseLong(advertiserId));
            videoMaterialAuditTask.setVideoUrl(videoMaterialAuditFile.getVideoUrl());
            videoMaterialAuditTask.setUrl(videoMaterialAuditFile.getUrl());
            videoMaterialAuditTask.setAdvertiserSubject(advertiserSubject);
            videoMaterialAuditTask.setAdvertiserName(advertiserName);
            videoMaterialAuditTask.setObjectId(opeanMaterialAuditResutRespVo.getObjectId());
            videoMaterialAuditTask.setCorporateId(corporateId);
            videoMaterialAuditTask.setAcctTypeId(videoMaterialAuditFile.getAcctTypeId());
            videoMaterialAuditTask.setPosterUrl(videoMaterialAuditFile.getPosterUrl());
            videoMaterialAuditTask.setCorporateId(corporateId);
            videoMaterialAuditTask.setAgentId(videoMaterialAuditFile.getAgentId());
            videoMaterialAuditTask.setCreateBy(userId);
            videoMaterialAuditTask.setCreateTime(new Date());
            int i = videoMaterialAuditTaskMapper.insert(videoMaterialAuditTask);
            return i;
        }catch (Exception e){
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "营销素材送审异常");
        }
    }


    @Override
    public Page<MaterialAuditTaskRespVo> queryAuditTaskList(Integer pageIndex, Integer pageSize, Long videoId,Long corporateId) {
        Page page = new Page(pageIndex, pageSize);
        Page<MaterialAuditTaskRespVo> resultPage = videoMaterialAuditTaskMapper.queryAuditTaskList(page,videoId,corporateId);
        if (resultPage == null) {
            return new Page<>();
        }
        List<VideoMaterialAuditTask> updateVideoMaterialAuditTasks = new ArrayList<>();
        for (MaterialAuditTaskRespVo materialAuditTaskRespVo : resultPage.getRecords()) {
            if (materialAuditTaskRespVo.getAuditStatus() == null|| materialAuditTaskRespVo.getAuditStatus().equals("AUDITING")){
                String acctTypeClassName = materialAuditTaskRespVo.getPlatform();
                String agentTypeOcean = null;
                if (acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流")
                        || acctTypeClassName.equals("本地推") || acctTypeClassName.equals("巨量星图")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                } else if (acctTypeClassName.equals("巨量千川")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
                } else {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                }
                List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVos = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(materialAuditTaskRespVo.getAgentId(), agentTypeOcean);
                if (CollectionUtils.isEmpty(oneStopAuthInfoRespVos)) {
                   continue;
                }
                String authOwner = oneStopAuthInfoRespVos.get(0).getAccountOwnerId();
                Result<GetAuditResultRespVo> getAuditResultResult =oceanMaterialFeginService.getAuditResult(materialAuditTaskRespVo.getAdvertiserId(),
                        materialAuditTaskRespVo.getAgentId(), authOwner,materialAuditTaskRespVo.getPlatform(),materialAuditTaskRespVo.getObjectId());
                if (!getAuditResultResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) ||
                        (getAuditResultResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && getAuditResultResult.getData() == null)) {
                    continue;
                }
                AuditResultRespVo auditResultRespVo =getAuditResultResult.getData().getData();
                if (auditResultRespVo!=null){
                    materialAuditTaskRespVo.setAuditStatus(auditResultRespVo.getStatus());
                    materialAuditTaskRespVo.setReasonText(auditResultRespVo.getReasonText());
                    if (!auditResultRespVo.getStatus().equals("AUDITING")){
                        VideoMaterialAuditTask videoMaterialAuditTask = new VideoMaterialAuditTask();
                        videoMaterialAuditTask.setId(materialAuditTaskRespVo.getId());
                        videoMaterialAuditTask.setAuditStatus(auditResultRespVo.getStatus());
                        videoMaterialAuditTask.setReasonText(auditResultRespVo.getReasonText());
                        updateVideoMaterialAuditTasks.add(videoMaterialAuditTask);
                    }
                }
            }
        }
        //批量更新
        if(updateVideoMaterialAuditTasks.size()>0) {
            ThreadPoolUtil.getPool().execute(() -> videoMaterialAuditTaskMapper.batchUpdate(updateVideoMaterialAuditTasks));
        }
        return resultPage;
    }

    @Override
    public List<MaterialAuditTaskRespVo> getAuditTaskList(String videoId) {
        return  videoMaterialAuditTaskMapper.getAuditTaskList(videoId);
    }
}

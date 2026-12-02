package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.resp.MaterialAuditTaskRespVo;
import com.semple.manager.base.vo.resp.VideoMaterialAuditRespVo;

import java.util.List;

public interface VideoMaterialAuditService {


    /***
     * 上传视频素材
     * @param agentId
     * @param platform
     * @param url
     * @param fileName
     * @return
     */
    Integer upload(Long corporateId,String userId,Long agentId,Long acctTypeId,String url,String posterUrl,String fileName);



    Page<VideoMaterialAuditRespVo> queryMaterialList(Integer pageIndex, Integer pageSize,Long corporateId);




    Integer openMaterialAudit(Long id,String advertiserId,String advertiserSubject,String advertiserName,Long corporateId,String userId);



    Page<MaterialAuditTaskRespVo>  queryAuditTaskList(Integer pageIndex,Integer pageSize,Long videoId,Long corporateId);



    List<MaterialAuditTaskRespVo> getAuditTaskList(String videoId);
}

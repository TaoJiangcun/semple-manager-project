package com.semple.manager.out.service;

import com.semple.manager.out.vo.resp.GetAuditResultRespVo;
import com.semple.manager.out.vo.resp.OpenMaterialAuditRespVo;
import com.semple.manager.out.vo.resp.UploadVideoMaterialRespVo;

public interface OceanMaterialApiService {


    /***
     * 上传自产首发素材至方舟
     * @param acctId
     * @param agetId
     * @param videoUrl
     * @param authOwner
     * @param platform
     * @param videoFileName
     * @return
     */
    UploadVideoMaterialRespVo uploadVideoMaterial(Long acctId,Long agentId, String videoUrl,String authOwner, String platform, String videoFileName);


    /***
     * 营销素材预审
     * @param advertierId
     * @param agetId
     * @param authOwner
     * @param platform   投放平台
     * @param objectId 	需要取消送审的对象ID（由送审接口返回的object_id），送审时不填
     * @return
     */
    OpenMaterialAuditRespVo openMaterialAudit(Long advertierId, Long agentId, String authOwner, String platform, String videoId,Long objectId);


    /***
     * 获取素材审核结果
     * @param advertierId
     * @param agentId
     * @param authOwner
     * @param platform
     * @param objectId
     * @return
     */
    GetAuditResultRespVo getAuditResult(Long advertierId, Long agentId, String authOwner, String platform, Long objectId);

}

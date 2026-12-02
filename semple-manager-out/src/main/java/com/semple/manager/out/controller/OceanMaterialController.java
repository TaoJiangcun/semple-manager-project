package com.semple.manager.out.controller;


import com.semple.manager.out.service.OceanMaterialApiService;
import com.semple.manager.out.vo.resp.GetAuditResultRespVo;
import com.semple.manager.out.vo.resp.OpenMaterialAuditRespVo;
import com.semple.manager.out.vo.resp.UploadVideoMaterialRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ocean/material")
@Slf4j
public class OceanMaterialController {

    @Autowired
    private OceanMaterialApiService oceanMaterialApiService;


    /***
     * 上传视频素材
     * @param acctId
     * @param agentId
     * @param videoUrl
     * @param authOwner
     * @param platform
     * @param videoFileName
     * @return
     */
    @GetMapping("/uploadVideoMaterial")
    public Result<UploadVideoMaterialRespVo> uploadVideoMaterial(@RequestParam(value = "acctId") Long acctId,
                                                                 @RequestParam(value = "agentId") Long agentId,
                                                                 @RequestParam(value = "videoUrl") String videoUrl,
                                                                 @RequestParam(value = "authOwner") String authOwner,
                                                                 @RequestParam(value = "platform") String platform,
                                                                 @RequestParam(value = "videoFileName") String videoFileName){
        return Result.success(oceanMaterialApiService.uploadVideoMaterial(acctId,agentId,videoUrl,authOwner,platform,videoFileName));
    }


    /***
     * 营销素材预审
     * @param advertierId
     * @param agentId
     * @param authOwner
     * @param platform
     * @param videoId
     * @param objectId
     * @return
     */
    @GetMapping("/openMaterialAudit")
    public Result<OpenMaterialAuditRespVo> openMaterialAudit(@RequestParam(value = "advertierId") Long advertierId,
                                                               @RequestParam(value = "agentId") Long agentId,
                                                               @RequestParam(value = "authOwner") String authOwner,
                                                               @RequestParam(value = "platform") String platform,
                                                               @RequestParam(value = "videoId") String videoId,
                                                               @RequestParam(value = "objectId",required = false) Long objectId){
        return Result.success(oceanMaterialApiService.openMaterialAudit(advertierId,agentId,authOwner,platform,videoId,objectId));
    }


    /***
     * 获取素材审核结果
     * @param advertierId
     * @param agentId
     * @param authOwner
     * @param platform
     * @param objectId
     * @return
     */
    @GetMapping("/getAuditResult")
    public Result<GetAuditResultRespVo> getAuditResult(@RequestParam(value = "advertierId") Long advertierId,
                                                          @RequestParam(value = "agentId") Long agentId,
                                                          @RequestParam(value = "authOwner") String authOwner,
                                                          @RequestParam(value = "platform") String platform,
                                                          @RequestParam(value = "objectId") Long objectId){
        return Result.success(oceanMaterialApiService.getAuditResult(advertierId,agentId,authOwner,platform,objectId));
    }
}

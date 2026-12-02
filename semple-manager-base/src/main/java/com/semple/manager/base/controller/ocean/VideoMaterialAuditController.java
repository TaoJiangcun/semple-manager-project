package com.semple.manager.base.controller.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.VideoMaterialAuditService;
import com.semple.manager.base.vo.resp.MaterialAuditTaskRespVo;
import com.semple.manager.base.vo.resp.VideoMaterialAuditRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/video/material/")
public class VideoMaterialAuditController {



    private final VideoMaterialAuditService videoMaterialAuditService;


    /**
     * 上传视频素材
     * @param corporateId
     * @param userId
     * @param agentId
     * @param acctTypeId
     * @param url
     * @param fileName
     * @return
     */
    @GetMapping("upload")
    @PreAuthorize(prems = "video:material:upload")
    public Result<Integer> upload(@RequestHeader("corporateId") Long corporateId,
                                  @RequestHeader("userId") String userId,
                                  @RequestParam("agentId")Long agentId,
                         @RequestParam("acctTypeId")Long acctTypeId,
                         @RequestParam("url")String url,
                         @RequestParam("posterUrl")String posterUrl,
                         @RequestParam("fileName")String fileName){
        return Result.success(videoMaterialAuditService.upload(corporateId,userId,agentId,acctTypeId,url,posterUrl,fileName));
    }


    /**
     * 查询视频素材列表
     * @param pageIndex
     * @param pageSize
     * @param corporateId
     * @return
     */
    @GetMapping("queryMaterialList")
    @PreAuthorize(prems = "video:material:queryMaterialList")
    Result<Page<VideoMaterialAuditRespVo>> queryMaterialList(@RequestParam("pageIndex") Integer pageIndex,
                                                             @RequestParam("pageSize") Integer pageSize,
                                                             @RequestHeader("corporateId") Long corporateId){
        return Result.success(videoMaterialAuditService.queryMaterialList(pageIndex,pageSize,corporateId));
    }



    @GetMapping("openMaterialAudit")
    public Result<Integer> openMaterialAudit(@RequestParam("id") Long id,
                                       @RequestParam("advertiserId") String advertiserId,
                                       @RequestParam("advertiserSubject") String advertiserSubject,
                                       @RequestParam("advertiserName") String advertiserName,
                                       @RequestHeader("corporateId") Long corporateId,
                                             @RequestHeader("userId") String userId){
        return Result.success(videoMaterialAuditService.openMaterialAudit(id,advertiserId,advertiserSubject,advertiserName,corporateId,userId));
    }



    @GetMapping("queryAuditTaskList")
    @PreAuthorize(prems = "video:material:queryAuditTaskList")
    public Result<Page<MaterialAuditTaskRespVo>> queryAuditTaskList(@RequestParam("pageIndex") Integer pageIndex,
                                                                             @RequestParam("pageSize") Integer pageSize,
                                                                             @RequestParam(value = "videoId",required = false) Long videoId,
                                                                             @RequestHeader("corporateId") Long corporateId){
        return Result.success(videoMaterialAuditService.queryAuditTaskList(pageIndex,pageSize,videoId,corporateId));
    }


    @GetMapping("getAuditTaskList")
    public Result<List<MaterialAuditTaskRespVo>>  getAuditTaskList(@RequestParam("videoId") String videoId){
        return Result.success(videoMaterialAuditService.getAuditTaskList(videoId));
    }


}

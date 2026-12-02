package com.semple.manager.hotmaterialderive.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.hotmaterialderive.req.vo.AddVideoReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.UploadVideoCostRespVo;
import com.semple.manager.hotmaterialderive.service.HotMaterialUploadVideoCostService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/upload/video")
public class HotMaterialUploadVideoCostController {


    @Autowired
    private HotMaterialUploadVideoCostService hotMaterialUploadVideoCostService;



    @GetMapping("/queryList")
    public Result<Page<UploadVideoCostRespVo>> queryList(@RequestParam Integer pageIndex,
                                                         @RequestParam Integer pageSize,
                                                         @RequestHeader Long corporateId) {
        return Result.success(hotMaterialUploadVideoCostService.queryList(pageIndex, pageSize,corporateId));
    }



    @PostMapping("/add")
    public Result addVideo(@RequestBody AddVideoReqVo reqVo,
                           @RequestHeader Long corporateId,
                           @RequestHeader String userId){
        hotMaterialUploadVideoCostService.addVideo(reqVo, corporateId,userId);
        return Result.success();
    }

}

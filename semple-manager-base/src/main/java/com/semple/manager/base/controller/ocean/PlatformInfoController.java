package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.PlatformInfo;
import com.semple.manager.base.service.ocean.PlatformInfoService;
import com.semple.manager.base.vo.req.AddPlatformInfoReqVo;
import com.semple.manager.base.vo.req.QueryPlatformInfoReqVo;
import com.semple.manager.base.vo.resp.PlatformAgentCountRespVo;
import com.semple.manager.base.vo.resp.QueryPlatformInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @ClassName PlatformInfoController
 * @Description 平台信息
 * @Author aofaming
 * @Date 2024/7/8 19:28
 * @Version 1.0
 */
@RestController
@RequestMapping("/platformInfo/")
@Slf4j
public class PlatformInfoController {

    @Autowired
    private PlatformInfoService platformInfoService;



    @PostMapping("add")
    public Result<Integer> add(@RequestBody AddPlatformInfoReqVo addReqVo){
        return Result.success(platformInfoService.add(addReqVo));
    }


    @GetMapping("delete")
    public Result<Integer> add(@RequestParam("id") String id){
        return Result.success(platformInfoService.delete(id));
    }


    @PostMapping("queryList")
    public Result<Page<QueryPlatformInfoRespVo>> queryList(@RequestBody QueryPlatformInfoReqVo reqVo){
        return Result.success(platformInfoService.queryList(reqVo));
    }

    @PostMapping("queryAllByFeiShu")
    public Map<String,Object> queryAllByFeiShu(){
        return platformInfoService.queryAllByFeiShu();
    }


    @GetMapping("queryAll")
    public Result<List<PlatformInfo>> queryAll(){
        return Result.success(platformInfoService.queryAll());
    }

    @GetMapping("platformAgentCount")
    public Result<List<PlatformAgentCountRespVo>> platformAgentCount(@RequestHeader("corporateId") Long corporateId){
        return Result.success(platformInfoService.getPlatformAgentCount(corporateId));
    }
}

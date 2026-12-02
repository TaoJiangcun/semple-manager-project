package com.semple.manager.hotmaterialderive.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.hotmaterialderive.annotation.PreAuthorize;
import com.semple.manager.hotmaterialderive.req.vo.QueryMaterialReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.QueryAllMaterialRespVo;
import com.semple.manager.hotmaterialderive.resp.vo.QueryMaterialRespVo;
import com.semple.manager.hotmaterialderive.service.HotMaterialAdvertiserCostService;
import com.semple.manager.utils.util.Result;
import com.semple.manager.utils.util.ThreadPoolUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cost/")
@Slf4j
public class HotMaterialAdvertiserCostController {


    @Autowired
    private HotMaterialAdvertiserCostService advertiserCostService;


    /***
     * 查询代理是商视频素材消耗
     * @param reqVo
     * @return
     */

    @PreAuthorize(prems = "material:queryList")
    @PostMapping("/queryList")
    public Result<Page<QueryMaterialRespVo>> queryList(@RequestBody QueryMaterialReqVo reqVo, @RequestHeader Long corporateId) {
        return Result.success(advertiserCostService.queryMaterialByCost(reqVo, corporateId));
    }


    /***
     * 查询所有视频素材
     * @param agentId
     * @return
     */
    @PreAuthorize(prems = "material:queryList")
    @GetMapping("/queryAllVideo")
    public Result<List<QueryAllMaterialRespVo>> queryAllVideo(@RequestParam(value = "agentId", required = false) Long agentId,
                                                              @RequestParam(value = "advertiserId", required = false) String advertiserId,
                                                              @RequestHeader Long corporateId) {
        return Result.success(advertiserCostService.queryAllVideo(agentId, advertiserId, corporateId));
    }


    @GetMapping("/synAllVideo")
    public Result synAllVideo(@RequestParam("corporateId") Long corporateId) {
        ThreadPoolUtil.getPool().execute(() ->advertiserCostService.synAllVideo(corporateId));
        return Result.success();
    }


    @GetMapping("/synAdAdvertiserCost")
    public Result synAdAdvertiserCost(@RequestParam("corporateId") Long corporateId) {
        ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synAdAdvertiserCost(corporateId));
        return Result.success();
    }


    /***
     * 同步千川代理商视频素材消耗
     * @param corporateId
     * @return
     */
    @GetMapping("/synQianchuanAdvertiserCost")
    public Result synQianchuanAdvertiserCost(@RequestParam("corporateId") Long corporateId) {
        ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synQianchuanAdvertiserCost(corporateId));
        return Result.success();
    }


    /***
     * 同步已上传的ad代理商视频素材消耗
     * @param corporateId
     * @return
     */
    @GetMapping("/synUploadAdAdvertiserCost")
    public Result synUploadAdAdvertiserCost(@RequestParam("corporateId") Long corporateId) {
        ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synUploadAdAdvertiserCost(corporateId));
        return Result.success();
    }


    /***
     * 同步已上传的千川代理商视频素材消耗
     * @param corporateId
     * @return
     */
    @GetMapping("/synUploadQianchuanAdvertiserCost")
    public Result synUploadQianchuanAdvertiserCost(@RequestParam("corporateId") Long corporateId) {
        ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synUploadQianchuanAdvertiserCost(corporateId));
        return Result.success();
    }


    /***
     * 同步ad 视频素材数据
     * @param corporateId
     * @return
     */
    @GetMapping("/synAdAdvertiserMaterialData")
    public Result synAdAdvertiserMaterialData(@RequestParam("corporateId") Long corporateId) {
        ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synAdAdvertiserMaterialData(corporateId));
        return Result.success();
    }


    /***
     * 同步千川视频素材数据
     * @param corporateId
     * @return
     */
    @GetMapping("/synQianchuanAdvertiserMaterialData")
    public Result synQianchuanAdvertiserMaterialData(@RequestParam("corporateId") Long corporateId) {
        ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synQianchuanAdvertiserMaterialData(corporateId));
        return Result.success();
    }
}

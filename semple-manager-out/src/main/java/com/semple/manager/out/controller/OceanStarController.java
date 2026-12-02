package com.semple.manager.out.controller;

import com.semple.manager.common.service.OceanStarService;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName OceanAdApiController
 * @Description 巨量广告接口
 * @Author aofaming
 * @Date 2023/12/1 17:20
 * @Version 1.0
 */
@RestController
@RequestMapping("/oceanstar/")
@Slf4j
public class OceanStarController {

    @Autowired
    private OceanStarService oceanStarService;






    /***
     * 获取星图广告主账户信息
     * @author aofaming
     * @date 2024/8/24 14:04
       * @param accessToken 
 * @param advertiserId 
       * @return Result<GetAdvAcctInfoRespVo> 
     */
    @GetMapping("getStarInfo")
    public Result<GetAdvAcctInfoRespVo> getAccountInfo(@RequestParam("accessToken") String accessToken,@RequestParam("starId") Long starId){
        return Result.success(oceanStarService.getAccountInfo(accessToken,starId));
    }
}

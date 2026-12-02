package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.OceanAdHystrix;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.out.vo.resp.QueryAdvAcctInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @ClassName OceanAdService
 * @Description 巨量广告fegin接口
 * @Author aofaming
 * @Date 2024/3/21 11:03
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "oceanAdFeignService",fallback = OceanAdHystrix.class,path = "/api")
public interface OceanAdFeignService {


     /***
      * 批量刷新星裴巨量广告用户access_token
      * @author aofaming
      * @date 2024/3/21 11:08
        
        * @return Result 
      */
     @GetMapping("/out/oceanad/job/batchRefreshToken.do")
     Result batchRefreshToken();


     /***
      * 批量刷新星裴巨量广告用户access_token
      * @author aofaming
      * @date 2024/3/21 11:08

      * @return Result
      */
     @GetMapping("/out/oceanad/job/updateScheduleTime.do")
     Result updateScheduleTime();


     /***
      * 生成广告计划操作日志
      * @author aofaming
      * @date 2024/3/21 11:08

      * @return Result
      */
     @GetMapping("/out/oceanad/job/generateAdLog.do")
     Result generateAdLog();


     /***
      * 获取转账结果
      * @author aofaming
      * @date 2024/5/28 20:13
        
        * @return Result 
      */
     @PostMapping("/out/oceanad/job/queryTransferResult.do")
     Result queryTransferResult();


     
     /***
      * 获取账户信息
      * @author aofaming
      * @date 2024/8/15 17:47
        * @param agentId 
 * @param userId 
 * @param advertiserId 
        * @return Result<GetAdvAcctInfoRespVo> 
      */
     @GetMapping("/out/oceanad/getAccountInfo")
     Result<GetAdvAcctInfoRespVo> getAccountInfo(@RequestParam("accessToken") String accessToken, @RequestParam("advertiserId") Long advertiserId);

     @GetMapping("/out/oceanad/queryAccountInfo")
     Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfo(@RequestParam("accessToken") String accessToken, @RequestParam("accountIds") List<Long> accountIds);

     }

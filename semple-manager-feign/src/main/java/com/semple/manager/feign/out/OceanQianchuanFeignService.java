package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.OceanQianchuanHystrix;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName OceanQianchuanService
 * @Description 巨量千川fegin接口
 * @Author aofaming
 * @Date 2024/3/21 11:10
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "oceanQianchuanFeignService",fallback = OceanQianchuanHystrix.class,path = "/api")
public interface OceanQianchuanFeignService {


    /***
     * 批量刷新星裴巨量千川用户access_token
     * @author aofaming
     * @date 2024/3/21 11:08

     * @return Result
     */
    @GetMapping("/out/oceanqianchuan/job/batchRefreshToken.do")
    Result batchRefreshToken();



    /***
     * 批量更新生成广告计划投放时间段
     * @author aofaming
     * @date 2024/3/21 11:08

     * @return Result
     */
    @GetMapping("/out/oceanqianchuan/job/updateScheduleTime.do")
    Result updateScheduleTime();


    /***
     * 批量更新生成广告计划投放时间段
     * @author aofaming
     * @date 2024/3/21 11:08

     * @return Result
     */
    @GetMapping("/out/oceanqianchuan/job/generateAdLog.do")
    Result generateAdLog();



    /***
     * 获取转账结果
     * @author aofaming
     * @date 2024/5/28 20:13
       
       * @return Result 
     */
    @PostMapping("/out/oceanqianchuan/job/queryTransferResult.do")
    Result queryTransferResult();



    /***
     * 获取广告账户信息
     * @author aofaming
     * @date 2024/8/15 17:27
       * @param agentId 
 * @param userId 
 * @param advertiserId 
       * @return Result<GetAdvAcctInfoRespVo> 
     */
    @GetMapping("/out/oceanqianchuan/getAccountInfo")
    Result<GetAdvAcctInfoRespVo> getAccountInfo(@RequestParam("accessToken") String accessToken, @RequestParam("advertiserId") Long advertiserId);
}

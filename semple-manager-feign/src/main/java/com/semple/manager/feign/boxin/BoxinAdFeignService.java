package com.semple.manager.feign.boxin;

import com.semple.manager.feign.boxin.hystrix.BoxinAdHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @ClassName AdFeignService
 * @Description 巨量广告fegin接口
 * @Author aofaming
 * @Date 2024/3/21 18:35
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-boxin", contextId = "boxinAdFeignService",fallback = BoxinAdHystrix.class)
public interface BoxinAdFeignService {



    /***
     * 批量刷新星裴巨量广告用户access_token
     * @author aofaming
     * @date 2024/3/21 11:08

     * @return Result
     */
    @GetMapping("/boxin/oceanad/job/batchRefreshToken.do")
    Result batchRefreshToken();


    /***
     * 批量更新生成广告计划投放时间段
     * @author aofaming
     * @date 2024/3/21 11:08

     * @return Result
     */
    @GetMapping("/boxin/oceanad/job/updateScheduleTime.do")
    Result updateScheduleTime();



    /***
     * 生成广告计划操作日志
     * @author aofaming
     * @date 2024/3/21 11:08

     * @return Result
     */
    @GetMapping("/boxin/oceanad/job/generateAdLog.do")
    Result generateAdLog();


    /***
     * 获取转账结果
     * @author aofaming
     * @date 2024/5/28 20:13

     * @return Result
     */
    @PostMapping("/boxin/oceanad/job/queryTransferResult.do")
    Result queryTransferResult();
}

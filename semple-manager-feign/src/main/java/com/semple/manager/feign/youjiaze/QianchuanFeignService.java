package com.semple.manager.feign.youjiaze;

import com.semple.manager.feign.out.hystrix.OceanQianchuanHystrix;
import com.semple.manager.feign.youjiaze.hystrix.QianchuanHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @ClassName QianchuanFeignService
 * @Description 巨量千川fegin接口熔断方法
 * @Author aofaming
 * @Date 2024/3/21 17:32
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-youjiaze", contextId = "qianchuanFeignService",fallback = QianchuanHystrix.class)
public interface QianchuanFeignService {



    /***
     * 批量刷新星裴巨量广告用户access_token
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
     * 生成广告计划操作日志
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

}

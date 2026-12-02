package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.AdAccountDataHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @ClassName: AdAccountDataFeignService
 * @Description:
 * @Author: qinjing
 * @Date:2024/3/22 16:38
 * @Version: 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "AdAccountDataFeignService",fallback = AdAccountDataHystrix.class,path = "/api")
public interface AdAccountDataFeignService {

    /***
     * @description 插入每天每小时的数据
     * @author qinjing
     * @date 2024/3/22 16:48
     */
    @GetMapping("/out/ad/thatDay.do")
    Result thatDay();

    /***
     * @description 最后三个月的数据查询
     * @author qinjing
     * @date 2024/3/22 16:48
     */
    @GetMapping("/out/ad/lastThreeMonths.do")
    Result lastThreeMonths();

    /***
     * @description 删除前三个月表第一天的数据
     * @author qinjing
     * @date 2024/3/22 16:48
     */
    @GetMapping("/out/ad/deleteDayOne.do")
    Result deleteDayOne();
}

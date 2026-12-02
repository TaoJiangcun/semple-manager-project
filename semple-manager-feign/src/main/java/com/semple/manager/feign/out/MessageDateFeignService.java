package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.MessageDateHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @ClassName: messageDateFeignServicer
 * @Description:
 * @Author: qinjing
 * @Date:2024/4/11 15:24
 * @Version: 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "MessageDateFeignService",fallback = MessageDateHystrix.class)
public interface MessageDateFeignService {

    /***
     * @description 获取公司数据总和、账号数据总和及其百分比
     * @author qinjing
     * @date 2024/4/11 15:27
     * @param
     * @returen
     */
    @GetMapping("/out/message/adRealTimeDataOverview.do")
    Result adRealTimeDataOverview();

    /***
     * @description 获取公司数据总和、账号数据总和及其百分比
     * @author qinjing
     * @date 2024/4/11 15:27
     * @param
     * @returen
     */
    @GetMapping("/out/message/qianchuanRealTimeDataOverview.do")
    Result qianchuanRealTimeDataOverview();
}

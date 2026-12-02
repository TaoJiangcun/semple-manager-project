package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.QianChuanAccountDataHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @ClassName: QianChuanAccountDataService
 * @Description:
 * @Author: qinjing
 * @Date:2024/3/22 17:27
 * @Version: 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "QianChuanAccountDataFeignService",fallback = QianChuanAccountDataHystrix.class,path = "/api")
public interface QianChuanAccountDataFeignService {


    /***
     * @description 插入每天每小时的数据
     * @author qinjing
     * @date 2024/3/22 16:48
     */
    @GetMapping("/out/qianchuan/thatDay.do")
    Result thatDay();

    /***
     * @description 最后三个月的数据查询
     * @author qinjing
     * @date 2024/3/22 16:48
     */
    @GetMapping("/out/qianchuan/lastThreeMonths.do")
    Result lastThreeMonths();

    /***
     * @description 删除前三个月表第一天的数据
     * @author qinjing
     * @date 2024/3/22 16:48
     */
    @GetMapping("/out/qianchuan/deleteDayOne.do")
    Result deleteDayOne();
}

package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.XhsDataReportFeignService;
import com.semple.manager.out.vo.resp.XhsReportOfflineAccountPageRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年09月03日 11:20
 * @description
 */
@Component
public class XhsDataReportHystrix implements XhsDataReportFeignService {
    @Override
    public Result<XhsReportOfflineAccountPageRespVo> getReportOfflineAccount(String token, Long advertiserId, String startDate, String endDate, String timeUnit, Integer pageNum, Integer pageSize) {
        return Result.error();
    }
}

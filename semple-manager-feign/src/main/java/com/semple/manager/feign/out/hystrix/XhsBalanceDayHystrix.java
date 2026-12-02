package com.semple.manager.feign.out.hystrix;

import com.semple.manager.base.vo.req.xhs.XhsBalanceDayFeignReqVo;
import com.semple.manager.feign.out.XhsBalanceDayFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/1/6 15:11
 * @description:
 */
@Component
public class XhsBalanceDayHystrix implements XhsBalanceDayFeignService {

    @Override
    public Result syncData(List<XhsBalanceDayFeignReqVo> paramList) {
        return Result.error();
    }
}

package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.XhsToolFeignService;
import com.semple.manager.out.vo.resp.XhsIndustryInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author feilong
 * @date 2025年09月02日 18:44
 * @description
 */
@Component
public class XhsToolHystrix implements XhsToolFeignService {
    @Override
    public Result<List<XhsIndustryInfoRespVo>> getXhsIndustryInfos(String token, Long advertiserId) {
        return Result.error();
    }
}

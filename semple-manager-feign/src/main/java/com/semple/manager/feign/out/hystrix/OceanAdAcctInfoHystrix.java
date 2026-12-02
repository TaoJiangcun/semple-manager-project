package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanAdAcctInfoFeignService;
import com.semple.manager.out.vo.resp.OceanAdAcctPublicInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author longfei
 * @classname OceanAdAcctInfoHystrix
 * @date 2024-09-26 16:50
 * @description 巨量广告账户熔断处理
 */
@Component
public class OceanAdAcctInfoHystrix implements OceanAdAcctInfoFeignService {

    @Override
    public Result<OceanAdAcctPublicInfoRespVo> getOneOceanAdAcctPublicInfo(String acctClassTypeName, Long corporateId, String userId, Long advertiserId) {
        return Result.error();
    }
}

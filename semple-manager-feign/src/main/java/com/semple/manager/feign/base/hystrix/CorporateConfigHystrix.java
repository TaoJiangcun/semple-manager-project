package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.feign.base.CorporateConfigFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName CorporateConfigHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/18 11:08
 * @Version 1.0
 */
@Component
public class CorporateConfigHystrix implements CorporateConfigFeignService {

    @Override
    public Result<CorporateConfigRespVo> findOne(Long corporateId, String corporationConfigTypeName) {
        return Result.error();
    }

    @Override
    public Result<CorporateConfigRespVo> selectOne(Long corporateId, String corporationConfigTypeName) {
        return Result.error();
    }
}

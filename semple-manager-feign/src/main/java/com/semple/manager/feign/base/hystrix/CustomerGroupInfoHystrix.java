package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddCustomerGroupInfoReqVo;
import com.semple.manager.feign.base.CustomerGroupInfoFeignService;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.stereotype.Component;


/**
 * @ClassName CustomerGroupInfoHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/15 10:07
 * @Version 1.0
 */
@Component
public class CustomerGroupInfoHystrix implements CustomerGroupInfoFeignService {

    @Override
    public Result<String> insert(@Valid AddCustomerGroupInfoReqVo addCustomerGroupInfoReqVo) {
        return Result.error();
    }
}

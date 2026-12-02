package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.GetCustByGroupIdRespVo;
import com.semple.manager.feign.base.CustomerInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName CustomerInfoHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/22 16:29
 * @Version 1.0
 */
@Component
public class CustomerInfoHystrix implements CustomerInfoFeginService {

    @Override
    public Result<GetCustByGroupIdRespVo> queryCustByGroupId(String groupId, String messagePlatformCode) {
        return Result.error();
    }

    @Override
    public Result<Boolean> queryXhsPayUserSettingByCustId(String custId) {
        return Result.error();
    }
}

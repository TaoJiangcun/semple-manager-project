package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.GetCustByGroupIdRespVo;
import com.semple.manager.feign.base.XhsCustomerInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;


/**
 * @author zengzhewen
 * @date 2025/5/12 09:53
 * @description: 小红书客户信息feign 熔断器
 */
@Component
public class XhsCustomerInfoHystrix implements XhsCustomerInfoFeginService {

    @Override
    public Result<GetCustByGroupIdRespVo> queryCustByGroupId(String groupId, String messagePlatformCode) {
        return Result.error();
    }
}

package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.CustomerPayRecordSecondaryFeignSeivice;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author zengzhewen
 * @date 2026/5/6 11:55
 * @description:
 */
@Component
public class CustomerPayRecordSecondaryFeignHystrix implements CustomerPayRecordSecondaryFeignSeivice {

    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}

package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.RebateInsertSecondApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * packageName com.semple.manager.feign.base.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInsertApprovalHystrix
 * @date 2024/8/20
 * @description TODO
 */
@Component
public class RebateInsertSecondApprovalFeginHystrix implements RebateInsertSecondApprovalFeginService {
    @Override
    public Result<String> updateInsertRebateApproval(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}

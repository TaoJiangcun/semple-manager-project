package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.TxRebateUpdateApprovalSecondFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * packageName com.semple.manager.feign.base.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className RebateUpdateApprovalFeginHystrix
 * @date 2024/8/20
 * @description TODO
 */
@Component
public class TxRebateUpdateSecondApprovalFeginHystrix implements TxRebateUpdateApprovalSecondFeginService {
    @Override
    public Result<String> updateUpdateRebateApproval(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}

package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.QueryApprovalTemplateRespVo;
import com.semple.manager.feign.base.ApprovalTemplateFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * packageName com.semple.manager.feign.base.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className ApprovalTemplateHystrix
 * @date 2024/8/20
 * @description TODO
 */

public class ApprovalTemplateFeginHystrix implements ApprovalTemplateFeginService {
    @Override
    public Result<List<QueryApprovalTemplateRespVo>> findList(Long corporateId,String templateCode) {
        return Result.error();
    }
}

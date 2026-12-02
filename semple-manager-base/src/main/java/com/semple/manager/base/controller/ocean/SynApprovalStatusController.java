package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.SynApprovalStatusService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName FeishuApprovalController
 * @Description 同步待审批状态
 * @Author aofaming
 * @Date 2024/11/29 13:58
 * @Version 1.0
 */
@RestController
@RequestMapping("/feiShuApproval")
public class SynApprovalStatusController {
    
    
    @Autowired
    private SynApprovalStatusService synApprovalStatusService;
    
    /***
     * 同步待审批状态
     * @author aofaming
     * @date 2024/11/29 16:59
       
       * @return Result 
     */
    @GetMapping("synFeishuApprovalStatus")
    public Result synFeishuApprovalStatus(){
        synApprovalStatusService.synFeishuApprovalStatus();
        return Result.success();
    }

}

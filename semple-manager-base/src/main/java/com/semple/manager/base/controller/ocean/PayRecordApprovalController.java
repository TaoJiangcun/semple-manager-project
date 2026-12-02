package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.service.ocean.PayRecordApprovalService;
import com.semple.manager.base.vo.req.QueryPayRecordApproveListReqVo;
import com.semple.manager.base.vo.resp.QueryApprovalFaillListRespVo;
import com.semple.manager.base.vo.resp.QueryPayRecordApprovalListRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


/**
 * @ClassName PayRecordApproveController
 * @Description 客户打款记录审批
 * @Author aofaming
 * @Date 2024/8/5 17:28
 * @Version 1.0
 */
@RestController
@RequestMapping("customer/payRecord/approve/")
public class PayRecordApprovalController {


    @Autowired
    private PayRecordApprovalService payRecordApprovalService;


    /***
     * 查询打款记录审核记录列表
     * @author aofaming
     * @date 2024/8/6 14:41
       * @param reqVo
       * @return Result<Page<QueryPayRecordApprovalListRespVo>>
     */
    @PostMapping("queryList")
    public Result<Page<QueryPayRecordApprovalListRespVo>> queryList(@Valid @RequestBody QueryPayRecordApproveListReqVo reqVo) {
        return Result.success(payRecordApprovalService.queryList(reqVo));
    }


    /***
     * 上传打款记录审核文件
     * @author aofaming
     * @date 2024/8/6 14:41
       * @param receivedStartTime
     * @param receivedEndTime
     * @param file
       * @return Result
     */
    @GetMapping("upload")
    public Result upload(@RequestParam("receivedStartTime") String receivedStartTime, @RequestParam("receivedEndTime") String receivedEndTime, @RequestParam("file") MultipartFile file) {
        payRecordApprovalService.upload(receivedStartTime, receivedEndTime, file);
        return Result.success();
    }


    /***
     * 查询打款审核失败记录列表
     * @author aofaming
     * @date 2024/8/6 15:15
       * @param pageIndex 
 * @param pageSize 
 * @param approvalId 
       * @return Result<Page<QueryApprovalFaillListRespVo>> 
     */
    @GetMapping("queryFailList")
    public Result<Page<QueryApprovalFaillListRespVo>> queryFailList(@RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                    @RequestParam(value = "approvalId", required = false) Long approvalId) {
        return Result.success(payRecordApprovalService.queryFailList(pageIndex,pageSize,approvalId));
    }


}

package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.CustomerReserveAcctUpdateRecordService;
import com.semple.manager.base.vo.req.AddCustReservUpdateRecordReqVo;
import com.semple.manager.base.vo.resp.QueryCustReserveUpdateRecordRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/customer/reserve/updateRecord/")
public class CustomerReserveAcctUpdateRecordController {


    @Autowired
    private CustomerReserveAcctUpdateRecordService customerReserveAcctUpdateRecordService;


    /***
     * 添加资金账户更新记录
     * @param reqVo
     * @return
     */
    @PostMapping("/add")
    @PreAuthorize(prems = "customer:reserve:updateRecord:add")
    public Result<Integer> add(@Valid @RequestBody AddCustReservUpdateRecordReqVo reqVo) {
        return Result.success(customerReserveAcctUpdateRecordService.add(reqVo));
    }



    @GetMapping("/submitApproval")
    @PreAuthorize(prems = "customer:reserve::updateRecordsubmitApproval")
    public Result  submitApproval(@RequestParam(value = "id",required = true) String id,
                                  @RequestParam(value = "approvalStatus",required = true) Integer approvalStatus,
                                  @RequestParam(value = "refuseReason",required = false) String refuseReason){
        customerReserveAcctUpdateRecordService.submitApproval(id, approvalStatus, refuseReason);
        return Result.success();
    }

    /****
     * 分页查询资金账户更新记录
     * @param pageIndex
     * @param pageSize
     * @param custId
     * @param optType
     * @return
     */
    @GetMapping("/queryList")
    @PreAuthorize(prems = "customer:reserve:updateRecord:queryList")
    public Result<QueryCustReserveUpdateRecordRespVo> queryList(@RequestParam Integer pageIndex,
                                                                @RequestParam Integer pageSize,
                                                                @RequestParam(required = false) String custId,
                                                                @RequestParam(required = false) Integer optType,
                                                                @RequestParam(required = false) String id,
                                                                @RequestHeader Long corporateId,
                                                                @RequestParam(required = false) Integer approvalStatus)
    {
        return Result.success(customerReserveAcctUpdateRecordService.queryList(pageIndex,pageSize,custId,optType,id,corporateId,approvalStatus));
    }
}

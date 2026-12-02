package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.bean.vo.ExportTransRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.TransRecordExportServiceImpl;
import com.semple.manager.base.service.ocean.TransRecordService;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName TransRecordController
 * @Description 交易记录
 * @Author aofaming
 * @Date 2024/8/27 10:42
 * @Version 1.0
 */
@RestController
@RequestMapping("/trans/")
@Slf4j
public class TransRecordController {


    @Autowired
    private TransRecordService transRecordService;

    @Autowired
    private TransRecordExportServiceImpl transRecordExportService;


    /***
     * 添加交易记录
     * @author aofaming
     * @date 2024/8/27 11:02
     * @return Result<String>
     */
    @PostMapping("add")
    public Result add(@RequestBody List<AddTransRecordReqVo> list) {
        transRecordService.add(list);
        return Result.success();
    }


    /***
     * 更新交易状态为失败
     * @author aofaming
     * @date 2024/8/28 10:38
     * @return Result<Integer>
     */
    @PostMapping("updateFailStatus")
    public Result<Integer> updateFailStatus(@RequestBody UpdateTransRecordFailStatusReqVo reqVo) {
        return Result.success(transRecordService.updateFailStatus(reqVo));
    }

    @GetMapping("updateStatus")
    public Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
                                        @RequestParam("tranStatus") int tranStatus,
                                        @RequestParam("reason") String reason) {
        return Result.success(transRecordService.updateStatus(ids, tranStatus, reason));
    }


    /***
     * 自动交易,交易成功更新交易记录状态及备款
     * @author aofaming
     * @date 2024/8/29 12:07
       * @param reqVo
       * @return Result
     */
    @PostMapping("updateSuccessStatus")
    public Result<UpdateTransSuccessRespVo> updateSuccessStatus(@RequestBody UpdateTransStatusReqVo reqVo) {
        return Result.success(transRecordService.updateSuccessStatus(reqVo));
    }


    /***
     * 查询广告账户平台交易充值记录
     * @param advertiserIds
     * @param agentId
     * @return
     */
    @GetMapping("queryAdvRechagreList.do")
    public Result<Map<String, List<GetAdvRechargeRespVo>>> queryAdvRechagreList(@RequestParam("advertiserIds") List<Long> advertiserIds, @RequestParam Long agentId) {
        return Result.success(transRecordService.queryAdvRechagreList(advertiserIds, agentId));
    }


    /***
     * 查询广告账户平台交易充值记录
     * @param corporateId
     * @param pageIndex
     * @param pageSize
     * @param advertiserId
     * @param custId
     * @param customerReserveId
     * @return
     */
    @GetMapping("queryRechargeList")
    @PreAuthorize(prems = "adv:trans:queryRechargeList")
    public Result<List<QueryRechargeListRespVo>> queryRechargeList(@RequestHeader Long corporateId,
                                                                   @RequestParam("advertiserId") Long advertiserId,
                                                                   @RequestParam("custId") String custId,
                                                                   @RequestParam("customerReserveId") String customerReserveId) {
        return Result.success(transRecordService.queryRechargeList(advertiserId, custId, customerReserveId));
    }


    /***
     * 获取返点金额
     * @author aofaming
     * @date 2024/9/1 15:05
       * @param reqVoList
       * @return Result<BigDecimal>
     */

    @PostMapping("getReabteAmount")
    public Result<BigDecimal>  getReabteAmount(@RequestBody List<GetReabteAmountReqVo> reqVoList){
        return Result.success(transRecordService.getReabteAmount(reqVoList));
    }




    /***
     * 获取可转余额
     * @author aofaming
     * @date 2024/9/2 14:09
       * @param advertiserId
       * @param corporateId
       * @return Result<BigDecimal>
     */
    @GetMapping("getCanTransferAmount")
    public Result<BigDecimal> getCanTransferAmount(@RequestParam("advertiserId") Long advertiserId,
                                                   @RequestHeader Long corporateId){
        return Result.success(transRecordService.queryCanTransferAmount(advertiserId,corporateId));
    }


    /***
     * 提交退款申请
     * @author aofaming
     * @date 2024/9/2 14:10
       * @param reqVo
       * @return Result<Boolean>
     */
    @PostMapping("submitRefund")
    public Result<Boolean> submitRefund(@RequestBody SubmitRefundReqVo reqVo,@RequestHeader Long corporateId){
        reqVo.setCorporateId(corporateId);
        return Result.success(transRecordService.submitRefund(reqVo));
    }

    /***
     * 查询交易列表
     * @author aofaming
     * @date 2024/9/2 14:16
       * @param reqVo
       * @return Result<Page<QueryTransRecordRespVo>>
     */
    @PostMapping("queryList")
    @PreAuthorize(prems = "trans:queryList")
    public Result<Page<QueryTransRecordRespVo>> queryList(@RequestHeader Long corporateId, @RequestBody @Valid QueryTransRecordListReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(transRecordService.queryList(reqVo));
    }


    /***
     * 导出交易记录
     * @author aofaming
     * @date 2024/9/9 17:35
       * @param reqVo
       * @return Result<String>
     */
    @PostMapping("exportData")
    @SelectionScope(prems = "trans:queryList")
    public Result<Boolean> exportExcel(@RequestBody QueryTransRecordListReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(transRecordExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_LIST, userId, ExportTransRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }


    /***
     * 获取交易状态
     * @author aofaming
     * @date 2024/11/20 18:19
       * @param id
       * @return Result<Integer>
     */
    @GetMapping("getRecordStatus")
    public Result<Integer> getRecordStatus(@RequestParam("id") String id){
        return Result.success(transRecordService.getRecordStatus(id));
    }


    /**
     * 手动补单——查询转账记录
     */
    @PostMapping("queryTransferInfo")
    @PreAuthorize(prems = "adv:queryList")
    public Result<EnterOrderRespVo> queryTransferInfo(@RequestHeader Long corporateId, @Valid @RequestBody QueryTransferInfoReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(transRecordService.queryTransferInfo(reqVo));
    }

    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     * @return
     */
    @PostMapping("findFillInfo")
    @PreAuthorize(prems = "adv:queryList")
    public Result<List<EnterOrderTransactionDetailsRespVo>> findFillInfo(@RequestBody TransactionDetailsReqVo transactionDetailsReqVo,@RequestHeader Long corporateId) {
        return Result.success(transRecordService.findFillInfo(transactionDetailsReqVo,corporateId));
    }

    /**
     * 手动补单提交
     * @param saveTransRecordReqVo
     */
    @PostMapping("/saveTransRecord")
    @PreAuthorize(prems = "adv:queryList")
    public Result<Boolean> saveTransRecord(@Valid @RequestBody SaveTransRecordReqVo saveTransRecordReqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        saveTransRecordReqVo.setUserId(userId);
        saveTransRecordReqVo.setCorporateId(corporateId);
        return Result.success(transRecordService.saveTransRecord(saveTransRecordReqVo));
    }

    /**
     * 计算返点
     * @param pointType 返点类型
     * @param returnPoint 返点
     * @param amount 金额
     * @return
     */
    @GetMapping("/calculateRebatePolicy")
    public Result<String> calculateRebatePolicy(@RequestParam String pointType, @RequestParam String returnPoint, @RequestParam String amount) {
        BigDecimal postReturnAmount = ReturnPointUtil.getPostReturnAmount(pointType, new BigDecimal(returnPoint), new BigDecimal(amount));
        return Result.success(postReturnAmount.toPlainString());
    }

//    /**
//     * 手动补单——获取转账记录（2代）
//     */
//    @PostMapping("queryTransferInfoBySecond")
//    @PreAuthorize(prems = "adv:queryList")
//    public Result<EnterOrderRespVo> queryTransferInfoBySecond(@Valid @RequestBody QueryTransferInfoBySecondReqVo reqVo, @RequestHeader Long corporateId) {
//        reqVo.setCorporateId(corporateId);
//        return Result.success(transRecordService.queryTransferInfoBySecond(reqVo));
//    }
//
//    /**
//     * 手动补单提交
//     * @param reqVo
//     */
//    @PostMapping("/saveTransRecordBySecond")
//    @PreAuthorize(prems = "adv:queryList")
//    public Result<Boolean> saveTransRecordBySecond(@Valid @RequestBody SaveTransRecordBySecondReqVo reqVo, @RequestHeader Long corporateId) {
//        reqVo.setCorporateId(corporateId);
//        return Result.success(transRecordService.saveTransRecordBySecond(reqVo));
//    }

    /**
     * 删除补录订单
     * @return
     */
    @PreAuthorize(prems = "trans:removeSupplementOrder")
    @DeleteMapping("/removeSupplementOrder/{id}")
    public Result<Boolean> removeSupplementOrder(@PathVariable String id) {
        return Result.success(transRecordService.removeSupplementOrder(id));
    }


    /**
     * 手动更新转账成功
     * @return
     */
    @PostMapping("/updateSuccess")
    public Result<Boolean>  updateSuccess(@RequestBody UpdateTransferStatusReqVo reqVo,@RequestHeader Long corporateId){
        reqVo.setCorporateId(corporateId);
        return Result.success(transRecordService.updateSuccess(reqVo));
    }


    @GetMapping("/updateFail")
    public Result<Boolean>  updateFail(@RequestParam("id")String id,
                                       @RequestParam("reason") String reason,
                                       @RequestHeader Long corporateId){
        return Result.success(transRecordService.updateFail(id, reason, corporateId));
    }
}

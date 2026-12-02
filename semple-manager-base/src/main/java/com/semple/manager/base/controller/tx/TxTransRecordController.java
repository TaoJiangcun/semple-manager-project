package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportTxTransRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.tx.TxTransRecordExportServiceImpl;
import com.semple.manager.base.service.tx.TxTransRecordService;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransferStatusReqVo;
import com.semple.manager.base.vo.req.xhs.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 交易记录 控制器
 * @author zengzhewen
 * @date 2025/8/12 09:39
 */
@RestController
@RequestMapping("/tx/trans/")
@Slf4j
public class TxTransRecordController {


    @Autowired
    private TxTransRecordService txTransRecordService;

    @Autowired
    private TxTransRecordExportServiceImpl txTransRecordExportService;

    /**
     * 添加交易记录
     * @param list
     * @return
     */
    @PostMapping("add")
    public Result add(@RequestBody List<AddXhsTransRecordReqVo> list) {
        txTransRecordService.add(list);
        return Result.success();
    }


    /**
     * 更新交易状态为失败
     *
     * @param reqVo
     * @return
     */
    @PostMapping("updateFailStatus")
    public Result<Integer> updateFailStatus(@RequestBody XhsUpdateTransRecordFailStatusReqVo reqVo) {
        return Result.success(txTransRecordService.updateFailStatus(reqVo));
    }

    /**
     * 更新交易状态
     * @param ids
     * @param tranStatus
     * @param reason
     * @return
     */
    @GetMapping("updateStatus")
    public Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
                                        @RequestParam("tranStatus") int tranStatus,
                                        @RequestParam("reason") String reason) {
        return Result.success(txTransRecordService.updateStatus(ids, tranStatus, reason));
    }


    /**
     * 交易成功更新交易记录状态及备款
     * @param reqVo
     * @return
     */
    @PostMapping("updateSuccessStatus")
    public Result<UpdateTransSuccessRespVo> updateSuccessStatus(@RequestBody UpdateTransStatusReqVo reqVo) {
        return Result.success(txTransRecordService.updateSuccessStatus(reqVo));
    }


    /**
     * 查询广告账户平台交易充值记录
     * @param advertiserIds
     * @return
     */
    @GetMapping("queryAdvRechagreList")
    public Result<Map<String, List<GetAdvRechargeRespVo>>> queryAdvRechagreList(@RequestParam("advertiserIds") List<String> advertiserIds) {
        return Result.success(txTransRecordService.queryAdvRechagreList(advertiserIds));
    }


    /**
     * 查询交易列表
     * @param reqVo
     * @return
     */
    @PostMapping("queryList")
    @PreAuthorize(prems = "tx:trans:queryList")
    public Result<Page<QueryTransRecordRespVo>> queryList(@RequestBody @Valid QueryTransRecordListReqVo reqVo) {
        return Result.success(txTransRecordService.queryList(reqVo));
    }


    /**
     * 获取交易状态
     * @param id
     * @return
     */
    @GetMapping("getRecordStatus")
    public Result<Integer> getRecordStatus(@RequestParam("id") String id) {
        return Result.success(txTransRecordService.getRecordStatus(id));
    }


    /**
     * 补录订单——查询转账记录
     */
    @PostMapping("queryTransferInfo")
    public Result<EnterOrderTransferRecordRespVo> queryTransferInfo(@Valid @RequestBody QueryXhsTransferInfoReqVo reqVo,
                                                                     @RequestHeader String userId,
                                                                     @RequestHeader Long corporateId) {
        reqVo.setUserId(userId);
        return Result.success(txTransRecordService.queryTransferInfo(reqVo, false, corporateId));
    }

    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     * @return
     */
    @PostMapping("findFillInfo")
    public Result<List<EnterOrderTransactionDetailsRespVo>> findFillInfo(@RequestBody XhsTransactionDetailsReqVo transactionDetailsReqVo,
                                                                          @RequestHeader Long corporateId) {
        return Result.success(txTransRecordService.findFillInfo(transactionDetailsReqVo, corporateId));
    }

    /**
     * 手动补单提交
     * @param reqVo
     */
    @PostMapping("/saveTransRecord")
    @PreAuthorize(prems = "tx:trans:submit")
    public Result<Boolean> saveTransRecord(@Valid @RequestBody QueryXhsTransferInfoReqVo reqVo,
                                           @RequestHeader String userId,
                                           @RequestHeader Long corporateId) {
        reqVo.setUserId(userId);
        if (reqVo.getChangeFundAccount() == null) {
            return Result.error("资金选项不能为空");
        }
        return Result.success(txTransRecordService.saveTransRecord(reqVo, false, corporateId));
    }

    /**
     * 计算返点
     * @param pointType   返点类型
     * @param returnPoint 返点
     * @param amount      金额
     * @return
     */
    @GetMapping("/calculateRebatePolicy")
    public Result<String> calculateRebatePolicy(@RequestParam String pointType, @RequestParam String returnPoint, @RequestParam String amount) {
        BigDecimal postReturnAmount = ReturnPointUtil.getPostReturnAmount(pointType, new BigDecimal(returnPoint), new BigDecimal(amount));
        return Result.success(postReturnAmount.toPlainString());
    }

    /**
     * 补录订单分页
     * @return
     */
    @PostMapping("/supplementPage")
    @PreAuthorize(prems = "tx:trans:supplementPage")
    public Result<Page<EnterXhsOrderTransferRecordRespVo>> supplementPage(@RequestBody SupplementPageReqVo param, @RequestHeader Long corporateId) {
        param.setCorporateId(corporateId);
        return Result.success(txTransRecordService.supplementPage(param));
    }

    /**
     * 交易记录导出
     * @param reqVo
     * @param userId
     * @return
     */
    @PostMapping("/export")
    @PreAuthorize(prems = "tx:trans:exportData")
    public Result<Boolean> exportData(@RequestBody SupplementPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txTransRecordExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_LIST, userId, ExportTxTransRecordVo.class, ExportSourceTypeEnum.TX));
    }


    /**
     * 导入订单信息
     * @param userId
     * @param corporateId
     * @param fileUrl
     */
    @GetMapping("/importExcel")
    @PreAuthorize(prems = "tx:trans:export")
    public Result<String> importExcel(@RequestHeader String userId,
                                      @RequestHeader Long corporateId,
                                      @RequestParam String fileUrl) {
        txTransRecordService.importExcel(userId, corporateId, fileUrl);
        return Result.success();
    }

    /**
     * 删除补录订单
     * @return
     */
    @PreAuthorize(prems = "tx:trans:removeSupplementOrder")
    @DeleteMapping("/removeSupplementOrder/{id}")
    public Result<Boolean> removeSupplementOrder(@PathVariable String id) {
        return Result.success(txTransRecordService.removeSupplementOrder(id));
    }



    /**
     * 手动更新转账成功
     * @return
     */
    @PostMapping("/updateSuccess")
    public Result<Boolean>  updateSuccess(@RequestBody UpdateTransferStatusReqVo reqVo, @RequestHeader Long corporateId){
        reqVo.setCorporateId(corporateId);
        return Result.success(txTransRecordService.updateSuccess(reqVo));
    }


    @GetMapping("/updateFail")
    public Result<Boolean>  updateFail(@RequestParam("id")String id,
                                       @RequestParam("reason") String reason,
                                       @RequestHeader Long corporateId){
        return Result.success(txTransRecordService.updateFail(id, reason, corporateId));
    }

}

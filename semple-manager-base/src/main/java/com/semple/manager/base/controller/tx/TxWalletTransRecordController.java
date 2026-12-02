/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportTxWalletDetailRecordVo;
import com.semple.manager.base.bean.vo.ExportTxWalletRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.tx.TxWalletTransRecordDetailExportServiceImpl;
import com.semple.manager.base.export.service.tx.TxWalletTransRecordExportServiceImpl;
import com.semple.manager.base.service.tx.TxWalletTransRecordService;
import com.semple.manager.base.vo.req.AddWalletTransRecordReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.req.UpdateWalletTransStatusReqVo;
import com.semple.manager.base.vo.req.tx.QueryTxWalletTransReqVo;
import com.semple.manager.base.vo.req.tx.TxWalletSupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionDetailsReqVo;
import com.semple.manager.base.vo.resp.EnterOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.GetRechargeRespVo;
import com.semple.manager.base.vo.resp.GetWalletRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.base.vo.resp.WalletTransRecordRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 钱包转账交易记录表 控制器
 *
 * @author ZZW
 * @since 2025-03-04
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/tx/wallet/trans")
public class TxWalletTransRecordController {

    @Autowired
    private TxWalletTransRecordService txWalletTransRecordService;

    @Autowired
    private TxWalletTransRecordExportServiceImpl txWalletTransRecordExportService;

    @Autowired
    private TxWalletTransRecordDetailExportServiceImpl txWalletTransRecordDetailExportService;

    /***
     * 添加交易记录
     * @author aofaming
     * @date 2024/8/27 11:02
     * @param reqVo
     * @return Result<String>
     */
    @PostMapping("add")
    public Result add(@RequestBody List<AddWalletTransRecordReqVo> reqVo) {
        txWalletTransRecordService.batchAdd(reqVo);
        return Result.success();
    }


    /***
     * 更新交易状态为失败
     * @author aofaming
     * @return Result<Integer>
     */
    @PostMapping("updateFailStatus")
    public Result updateFailStatus(@RequestBody UpdateWalletTransRecordFailStatusReqVo reqVo) {
        txWalletTransRecordService.updateFailStatus(reqVo);
        return Result.success();
    }

    /***
     * 更新交易状态
     * @return
     */
    @GetMapping("updateStatus")
    public Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
                                        @RequestParam("tranStatus") int tranStatus,
                                        @RequestParam("reason") String reason) {
        return Result.success(txWalletTransRecordService.updateStatus(ids, tranStatus, reason));
    }

    /***
     * 更新交易状态为成功
     * @param reqVo
     * @return
     */
    @PostMapping("updateSuccessStatus")
    public Result<UpdateTransSuccessRespVo> updateSuccessStatus(@RequestBody UpdateWalletTransStatusReqVo reqVo) {
        return Result.success(txWalletTransRecordService.updateSuccessStatus(reqVo));
    }


    /***
     * 查询钱包账户平台交易充值记录
     * @return
     */
    @GetMapping("queryRechagreList")
    public Result<Map<String,List<GetWalletRechargeRespVo>>> queryRechagreList(@RequestParam("walletIds") List<Long>  walletIds){
        return Result.success(txWalletTransRecordService.queryRechagreList(walletIds));
    }

    /**
     * 补录订单——查询转账记录
     */
    @PreAuthorize(prems = "tx:wallet:supplementary")
    @PostMapping("queryTransferInfo")
    public Result<EnterOrderTransferRecordRespVo> queryTransferInfo(@Valid @RequestBody QueryTxWalletTransReqVo reqVo, @RequestHeader String userId) {
        if (reqVo.getTransferType() == TransferTypeEnum.RECHARGE.getType() && StringUtils.isBlank(reqVo.getCustomerReserveId())) {
            return Result.error("资金账户不能为空");
        }
        reqVo.setUserId(userId);
        return Result.success(txWalletTransRecordService.queryTransferInfo(reqVo, false));
    }

    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     * @return
     */
    @PreAuthorize(prems = "tx:wallet:supplementary")
    @PostMapping("findFillInfo")
    public Result<List<EnterOrderTransactionDetailsRespVo>> findFillInfo(@RequestBody XhsTransactionDetailsReqVo transactionDetailsReqVo) {
        return Result.success(txWalletTransRecordService.findFillInfo(transactionDetailsReqVo));
    }

    /**
     * 手动补单提交
     * @param reqVo
     */
    @PreAuthorize(prems = "tx:wallet:supplementary")
    @PostMapping("/saveTransRecord")
    public Result<Boolean> saveTransRecord(@Valid @RequestBody QueryTxWalletTransReqVo reqVo,@RequestHeader String userId) {
        reqVo.setUserId(userId);
        if (reqVo.getChangeFundAccount() == null) {
            return Result.error("资金选项不能为空");
        }
        return Result.success(txWalletTransRecordService.saveTransRecord(reqVo, false));
    }

    /**
     * 补录订单分页
     * @return
     */
    @PreAuthorize(prems = "tx:wallet:page")
    @PostMapping("/supplementPage")
    public Result<Page<EnterXhsOrderTransferRecordRespVo>> supplementPage(@RequestBody TxWalletSupplementOceanPageReqVo param, @RequestHeader Long corporateId) {
        param.setCorporateId(corporateId);
        return Result.success(txWalletTransRecordService.supplementPage(param));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "tx:walletTrans:page")
    public Result<Page<WalletTransRecordRespVo>> findPage(
            @RequestHeader("corporateId")Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "tranType", required = false) Integer tranType,
            @RequestParam(value = "tranStatus", required = false) Integer tranStatus,
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm") @RequestParam(value = "tranStartTime", required = false) Date tranStartTime,
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm") @RequestParam(value = "tranEndTime", required = false) Date tranEndTime,
            @RequestParam(value = "custId", required = false) String custId,
            @RequestParam(value = "tranInWalletName", required = false) String tranInWalletName,
            @RequestParam(value = "tranOutWalletName", required = false) String tranOutWalletName,
            @RequestParam(value = "tranNo", required = false) String transNo,
            @RequestParam(value = "orderType", required = false) Integer orderType){
        return Result.success(txWalletTransRecordService.findPage(
                corporateId, pageIndex, pageSize, tranType, tranStatus, tranStartTime, tranEndTime,
                custId, tranInWalletName, tranOutWalletName, transNo,orderType
        ));
    }
    /**
     * 导出交易记录
     *
     * @param reqVo
     * @param userId
     * @return
     */
    @PostMapping("/export")
    @PreAuthorize(prems = "tx:wallet:export")
    public Result<Boolean> exportData(@RequestBody TxWalletSupplementOceanPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txWalletTransRecordExportService.executeExport(reqVo, ExportTypeEnum.WALLET_TRANS_RECORD_LIST, userId, ExportTxWalletRecordVo.class, ExportSourceTypeEnum.TX));
    }


    /**
     * 导出交易明细
     *
     * @param reqVo
     * @param userId
     * @param corporateId
     * @return
     */
    @PostMapping("/exportDetail")
    @PreAuthorize(prems = "tx:wallet:exportDetail")
    public Result<Boolean> exportDetail(@RequestBody TxWalletSupplementOceanPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txWalletTransRecordDetailExportService.executeExport(reqVo, ExportTypeEnum.WALLET_TRANS_RECORD_DETAIL_LIST, userId, ExportTxWalletDetailRecordVo.class, ExportSourceTypeEnum.TX));
    }

}

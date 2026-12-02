package com.semple.manager.base.service.ocean;

import com.semple.manager.base.bean.vo.ImportSupplementTransRecordVo;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.enums.TransferTypeEnum;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/4 15:01
 * @description: 钱包补单
 */

public interface WalletSupplementService {

    /**
     * 查询转账记录
     */
    EnterWalletOrderRespVo queryTransferInfo(QueryWalletTransferInfoReqVo reqVo);

    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     *
     * @param transactionWalletDetails
     * @return
     */
    List<EnterWalletOrderTransactionDetailsRespVo> findFillInfo(TransactionWalletDetailsReqVo transactionWalletDetails);

    /**
     * 手动补单提交
     * @param saveWalletTransRecordReqVo
     * @return
     */
    Boolean saveTransRecord(SaveWalletTransRecordReqVo saveWalletTransRecordReqVo);

    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     * @param transferSerial 资金账户剩余金额
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount 资金账户剩余金额
     * @param acctId 实际代理商id acct_type_info表acct_id
     */
    String saveRecords(String transferSerial, int type, EnterWalletOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, String acctId);

    /**
     * 导入钱包补录订单
     * @param userId
     * @param corporateId
     * @param fileName
     */
    void importSupplementExcel(String userId, Long corporateId, String fileName);


    void doImportSupplementExcel(List<ImportSupplementTransRecordVo> importSupplementTransRecordVoList,String userId, Long corporateId, String fileName);

    /**
     * 写入录入的订单信息
     * @param transRecordVo
     */
    void extendSupplementTransSave(ImportSupplementTransRecordVo transRecordVo);
}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.Result;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName TransRecordService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/26 19:07
 * @Version 1.0
 */
public interface TransRecordService {




    /***
     * 添加交易记录
     * @author aofaming
     * @date 2024/8/27 9:38
       * @param reqVo 
       * @return int 
     */
    void add(List<AddTransRecordReqVo> list);



    /***
     * 更新交易状态为失败
     * @author aofaming
     * @date 2024/8/28 10:32
       * @param id
 * @param tranStatus
 * @param reason
       * @return int
     */
    int updateFailStatus(UpdateTransRecordFailStatusReqVo reqVo);




    /***
     * 交易成功更新交易记录状态及备款
     * @author aofaming
     * @date 2024/8/29 12:04
       * @param reqVo

     */
    UpdateTransSuccessRespVo updateSuccessStatus(UpdateTransStatusReqVo reqVo);



    /***
     * 更新交易状态
     * @author aofaming
     * @date 2024/8/28 14:23
       * @param id 
 * @param tranStatus 
 * @param reason 
       * @return int 
     */
    int updateStatus(String[] ids,int tranStatus,String reason);


    /***
     * 查询广告账户充值记录
     * @author aofaming
     * @date 2024/8/29 19:06
       * @param advertiserIds
       * @return List<GetAdvRechargeRespVo> 
     */
    Map<String,List<GetAdvRechargeRespVo>> queryAdvRechagreList(List<Long> advertiserIds, Long agentId);




    /***
     * 查询交易列表
     * @author aofaming
     * @date 2024/9/2 14:15
       * @param reqVo 
       * @return Page<QueryTransRecordRespVo> 
     */
    Page<QueryTransRecordRespVo> queryList(QueryTransRecordListReqVo reqVo);





    /*********
     * 查询充值列表
     * @author aofaming
     * @date 2024/9/2 14:15
       * @param pageIndex
       * @param pageSize
       * @param advertiserId
       * @param custId
       * @param customerReserveId
       * @return Page<QueryRechargeListRespVo>
     */
    List<QueryRechargeListRespVo> queryRechargeList(Long advertiserId,String custId,String customerReserveId);



    /***
     * 获取返点金额
     * @author aofaming
     * @date 2024/9/5 10:09
       * @param reqVoList
       * @return BigDecimal
     */
    BigDecimal  getReabteAmount(List<GetReabteAmountReqVo> reqVoList);
    /***
     * 查询可转账金额
     * @author aofaming
     * @date 2024/9/5 10:09
       * @param advertiserId
       * @param corporateId
       * @return BigDecimal
     */
    BigDecimal queryCanTransferAmount(Long advertiserId,Long corporateId);




    /***
     * 提交退款
     * @author aofaming
     * @date 2024/9/6 11:05
       * @param reqVo
       * @return boolean
     */
    boolean submitRefund(SubmitRefundReqVo reqVo);
    /***
     * 导出交易记录
     * @author aofaming
     * @date 2024/9/9 17:32
       * @param reqVo 
       * @return String 
     */
    String exportData(QueryTransRecordListReqVo reqVo);




    /***
     * 获取交易状态
     * @author aofaming
     * @date 2024/11/20 18:11
       * @param id 
       * @return String 
     */
    Integer getRecordStatus(String id);


    /**
     * 查询转账记录
     */
    EnterOrderRespVo queryTransferInfo(QueryTransferInfoReqVo reqVo);

    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     *
     * @param transactionDetailsReqVo
     * @return
     */
    List<EnterOrderTransactionDetailsRespVo> findFillInfo(TransactionDetailsReqVo transactionDetailsReqVo,Long corporateId);

    /**
     * 手动补单提交
     * @param saveTransRecordReqVo
     * @return
     */
    Boolean saveTransRecord(SaveTransRecordReqVo saveTransRecordReqVo);

    /**
     * 执行保存
     * @param transferRecord 转账记录
     * @param param 入参
     * @param type 交易类型 {@link TransferTypeEnum}
     */
    void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, SaveTransRecordReqVo param, Integer type, Long corporateId);

    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     * @param transferSerial 资金账户剩余金额
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount 资金账户剩余金额
     * @param acctId 实际代理商id acct_type_info表acct_id
     */
    String saveRecords(String transferSerial, int type, EnterOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, String acctId, Integer changeFundAccount, String deductFundRemark);


//    /**
//     * 手动补单——获取转账记录（2代）
//     */
//    @Deprecated
//    EnterOrderRespVo queryTransferInfoBySecond(QueryTransferInfoBySecondReqVo reqVo,Long corporateId);
//
//    /**
//     * 手动补单提交（2代）
//     * @param saveTransRecordBySecondReqVo
//     * @return
//     */
//    @Deprecated
//    Boolean saveTransRecordBySecond(SaveTransRecordBySecondReqVo saveTransRecordBySecondReqVo,Long corporateId);

    /**
     * 删除补录订单
     * @param id
     * @return
     */
    Boolean removeSupplementOrder(String id);

    /**
     * 删除交易记录和详情
     * @param id
     * @return
     */
    Boolean deleteByRecordId(String id);


    /****
     * 手动更新为交易成功
     * @param reqVo
     * @return
     */
    Boolean updateSuccess(UpdateTransferStatusReqVo reqVo);


    /***
     *
     * @param id
     * @param reason
     * @param corporateId
     * @return
     */
    Boolean updateFail(String id,String reason,Long corporateId);
}

package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxTransRecord;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransferStatusReqVo;
import com.semple.manager.base.vo.req.xhs.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/8/12 09:39
 * @description: 腾讯转账交易记录
 */
public interface TxTransRecordService extends IService<TxTransRecord> {


    /**
     * 添加交易记录
     * @param list
     * @return
     */
    void add(List<AddXhsTransRecordReqVo> list);


    /**
     * 更新交易状态为失败
     * @param reqVo
     * @return
     */
    int updateFailStatus(XhsUpdateTransRecordFailStatusReqVo reqVo);


    /**
     * 交易成功更新交易记录状态及备款
     * @param reqVo
     * @return
     */
    UpdateTransSuccessRespVo updateSuccessStatus(UpdateTransStatusReqVo reqVo);


    /**
     * 更新交易状态
     * @param ids
     * @param tranStatus
     * @param reason
     * @return
     */
    int updateStatus(String[] ids, int tranStatus, String reason);


    /**
     * 查询广告账户充值记录
     * @param advertiserIds
     * @return
     */
    Map<String,List<GetAdvRechargeRespVo>> queryAdvRechagreList(List<String> advertiserIds);


    /**
     * 查询交易列表
     * @param reqVo
     * @return
     */
    Page<QueryTransRecordRespVo> queryList(QueryTransRecordListReqVo reqVo);

    /**
     * 获取交易状态
     * @param id
     * @return
     */
    Integer getRecordStatus(String id);


    /**
     * 查询转账记录
     * @param reqVo
     * @param isImport 是否导入（导入时不做金额判断，补录时金额只能是正整数，导入时不做判断）
     * @param corporateId 当前公司 ID
     * @return
     */
    EnterOrderTransferRecordRespVo queryTransferInfo(QueryXhsTransferInfoReqVo reqVo, boolean isImport, Long corporateId);


    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     * @param transactionDetailsReqVo
     * @param corporateId 当前公司 ID
     * @return
     */
    List<EnterOrderTransactionDetailsRespVo> findFillInfo(XhsTransactionDetailsReqVo transactionDetailsReqVo, Long corporateId);


    /**
     * 手动补单提交
     * @param param
     * @param isImport 是否导入（导入时不做金额判断，补录时金额只能是正整数，导入时不做判断）
     * @param corporateId 当前公司 ID
     * @return
     */
    Boolean saveTransRecord(QueryXhsTransferInfoReqVo param, boolean isImport, Long corporateId);

    /**
     * 执行保存
     * @param transferRecord 转账记录
     * @param param 入参
     */
    void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, QueryXhsTransferInfoReqVo param, Long corporateId);

    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount 资金账户剩余金额
     */
    String saveRecords(int type, EnterOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, Integer changeFundAccount, String deductFundRemark);

    /**
     * 补录订单分页
     * @param param
     * @return
     */
    Page<EnterXhsOrderTransferRecordRespVo> supplementPage(SupplementPageReqVo param);

    /**
     * 导入订单信息
     * @param userId
     * @param corporateId
     * @param fileUrl
     */
    void importExcel(String userId, Long corporateId, String fileUrl);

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




    /**
     * 手动更新转账成功
     * @param reqVo
     * @return
     */
    Boolean updateSuccess(UpdateTransferStatusReqVo reqVo);



    /**
     * 手动更新转账失败
     * @param id
     * @param reason
     * @return
     */
    Boolean updateFail(String id, String reason,Long corporateId);
}

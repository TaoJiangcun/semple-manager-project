package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsTransRecord;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.UpdateTransferStatusReqVo;
import com.semple.manager.base.vo.req.xhs.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.xhs.ImportXhsTransRecordVo;
import com.semple.manager.utils.enums.TransferTypeEnum;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/3/20 10:20
 * @description: 小红书转账交易记录
 */
public interface XhsTransRecordService extends IService<XhsTransRecord> {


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
     * 导出交易记录
     * @param reqVo
     * @return
     */
    String exportData(QueryTransRecordListReqVo reqVo);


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
     * @return
     */
    EnterOrderTransferRecordRespVo queryTransferInfo(QueryXhsTransferInfoReqVo reqVo, boolean isImport);


    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     * @param transactionDetailsReqVo
     * @return
     */
    List<EnterOrderTransactionDetailsRespVo> findFillInfo(XhsTransactionDetailsReqVo transactionDetailsReqVo);


    /**
     * 手动补单提交
     * @param param
     * @param isImport 是否导入（导入时不做金额判断，补录时金额只能是正整数，导入时不做判断）
     * @return
     */
    Boolean saveTransRecord(QueryXhsTransferInfoReqVo param, boolean isImport);

    /**
     * 执行保存
     * @param transferRecord 转账记录
     * @param param 入参
     */
    void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, QueryXhsTransferInfoReqVo param);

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


    void doImportExcel(List<ImportXhsTransRecordVo> importXhsTransRecordVoList,String userId, Long corporateId, String fileUrl);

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

    /**
     * 写入小红书交易资金类型明细
     * @param param
     */
    void addXhsTransRecordWalletDetail(AddXhsTransRecordWalletDetailReqVo param);

    /**
     * 更新小红书交易资金类型明细状态
     * @param id
     * @param isSuccess
     * @return
     */
    Integer updateXhsTransRecordWalletStatus(Long id, Boolean isSuccess);

}

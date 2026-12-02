package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.xhs.QueryXhsTransferInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionDetailsReqVo;
import com.semple.manager.base.vo.resp.EnterOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.ImportOceanSecondaryReqVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/10/29 11:27
 * @description: 巨量二代订单
 */
public interface TransRecordOceanSecondaryService {

    /**
     * 查询转账记录
     * @param reqVo
     * @param isImport 是否导入（导入时不做金额判断，补录时金额只能是正整数，导入时不做判断）
     * @return
     */
    EnterOrderTransferRecordRespVo queryTransferInfo(QueryXhsTransferInfoReqVo reqVo, boolean isImport,Long corporateId);


    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     * @param transactionDetailsReqVo
     * @return
     */
    List<EnterOrderTransactionDetailsRespVo> findFillInfo(XhsTransactionDetailsReqVo transactionDetailsReqVo,Long corporateId);


    /**
     * 手动补单提交
     * @param param
     * @param isImport 是否导入（导入时不做金额判断，补录时金额只能是正整数，导入时不做判断）
     * @return
     */
    Boolean saveTransRecord(QueryXhsTransferInfoReqVo param, boolean isImport,Long corporateId);

    /**
     * 执行保存
     * @param transferRecord 转账记录
     * @param param 入参
     */
    void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, QueryXhsTransferInfoReqVo param,Long corporateId);

    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount 资金账户剩余金额
     */
    String saveRecords(int type, EnterOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, Integer changeFundAccount);

    /**
     * 补录订单分页
     * @param param
     * @return
     */
    Page<EnterXhsOrderTransferRecordRespVo> supplementPage(SupplementOceanPageReqVo param);

    /**
     * 导入订单信息
     * @param userId
     * @param corporateId
     * @param fileUrl
     */
    void importExcel(String userId, Long corporateId, String fileUrl);

    /**
     * 实际导入——队列
     * @param importXhsTransRecordVoList
     * @param userId
     * @param corporateId
     * @param fileName
     * @param platformId
     */
    void doImportOceanExcel(List<ImportOceanSecondaryReqVo> importXhsTransRecordVoList, String userId, Long corporateId, String fileName, String platformId);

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

}

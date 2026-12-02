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
package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxTransRecordNewSecondary;
import com.semple.manager.base.vo.req.ChangeSecondaryRecordStatusReqVo;
import com.semple.manager.base.vo.req.CompanyPaidAmountReqVo;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.req.xhs.QueryXhsTransferInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionDetailsReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.tx.GetTxRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 腾讯二代交易记录表（新） 服务类
 *
 * @author zengzhewen
 * @since 2026-04-08
 */
public interface TxTransRecordNewSecondaryService extends IService<TxTransRecordNewSecondary> {



    /**
     * 添加交易记录
     * @param list
     * @return
     */
    void add(List<AddXhsTransRecordReqVo> list);
    /**
     * 更新交易状态
     * @param ids
     * @param tranStatus
     * @param reason
     * @return
     */
    int updateStatus(String[] ids, int tranStatus, String reason);
    /**
     * 查询转账记录
     * @param reqVo
     * @param isImport 是否导入（导入时不做金额判断，补录时金额只能是正整数，导入时不做判断）
     * @return
     */
    EnterOrderTransferRecordRespVo queryTransferInfo(QueryXhsTransferInfoReqVo reqVo, boolean isImport, Long corporateId);


    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     * @param transactionDetailsReqVo
     * @return
     */
    List<EnterOrderTransactionDetailsRespVo> findFillInfo(XhsTransactionDetailsReqVo transactionDetailsReqVo, Long corporateId);


    /**
     * 手动补单提交
     * @param param
     * @param isImport 是否导入（导入时不做金额判断，补录时金额只能是正整数，导入时不做判断）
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
     * 充值补单时，根据自定义返点计算客户实付和代理商利润
     * @param reqvo
     * @return
     */
    CompanyPaidAmountRespVo companyPaidAmount(CompanyPaidAmountReqVo reqvo);

    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount 资金账户剩余金额
     */
    Long saveRecords(int type, EnterOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, Integer changeFundAccount);

    /**
     * 补录订单分页
     * @param param
     * @return
     */
    Page<EnterXhsOrderTransferRecordRespVo> supplementPage(SupplementOceanPageReqVo param);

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
     * 更新状态
     * @param reqVo
     * @return
     */
    Boolean changStatus(ChangeSecondaryRecordStatusReqVo reqVo);




    Boolean updateCardMessage(String id, Long corporateId, String userId);

    /**
     * 查询广告账户充值记录
     * @param advertiserIds
     * @return
     */
    Map<String,List<GetAdvRechargeRespVo>> queryAdvRechagreList(List<String> advertiserIds,Long agentId);

    /**
     * 详情分页（导出用）
     * @param reqVo
     * @return
     */
    Page<QueryTransDetailRespVo> detailPage(SupplementOceanPageReqVo reqVo);



    Map<String,Long> getTranStatusCount(List<String> advertiserIds);



    GetTxRebateSecondInfoRespVo getRebateInfoByAgent(Long agentId, Date effectiveTime, Long industryClassId);



    GetTxRebateInfoRespVo getAcctHistoryRebate(Long advertiserId, Date effectiveTime, Long corporateId);

    void test();
}

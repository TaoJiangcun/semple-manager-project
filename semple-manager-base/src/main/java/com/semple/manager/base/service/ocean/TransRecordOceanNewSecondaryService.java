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
package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.TransRecordOceanNewSecondary;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.ChangeSecondaryRecordStatusReqVo;
import com.semple.manager.base.vo.req.CompanyPaidAmountReqVo;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.xhs.QueryXhsTransferInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionDetailsReqVo;
import com.semple.manager.base.vo.resp.CompanyPaidAmountRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetAdvertiserAcctRebateInfoRespVo;
import com.semple.manager.base.vo.resp.GetRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 巨量二代订单（新） 服务类
 *
 * @author zengzhewen
 * @since 2026-04-08
 */
public interface TransRecordOceanNewSecondaryService extends IService<TransRecordOceanNewSecondary> {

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


    /***
     * 更新已发送的飞书信息
     * @param id
     * @return
     */
    Boolean updateCardMessage(String id);

    /**
     * 详情分页（导出用）
     * @param reqVo
     * @return
     */
    Page<QueryTransDetailRespVo> detailPage(SupplementOceanPageReqVo reqVo);




    /***
     * 添加交易记录
     * @author aofaming
     * @date 2024/8/27 9:38
     * @param reqVo
     * @return int
     */
    void add(List<AddTransRecordReqVo> list);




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



    Map<String,Long> getTranStatusCount(List<String> advertiserIds);



    GetRebateSecondInfoRespVo getRebateInfoByAgent(Long agentId, Date effectiveTime, Long systemTagId, Long acctTypeId, Long industryTypeId);



    GetAdvertiserAcctRebateInfoRespVo getAcctHistoryRebate(Long advertiserId, Date effectiveTime);

    void test();
}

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
import com.semple.manager.base.bean.tx.TxWalletTransRecord;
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

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 钱包转账交易记录表 服务类
 *
 * @author ZZW
 * @since 2025-03-04
 */
public interface TxWalletTransRecordService extends IService<TxWalletTransRecord> {



    /***
     * 批量添加转账交易记录
     * @param reqVo
     */
    void batchAdd(List<AddWalletTransRecordReqVo> reqVo);


    /***
     * 更新转账交易记录为失败状态
     * @param reqVo
     */
    void updateFailStatus(UpdateWalletTransRecordFailStatusReqVo reqVo);


    /***
     * 更新转账交易记录状态
     */
    int updateStatus(String[] ids,int tranStatus,String reason);




    UpdateTransSuccessRespVo updateSuccessStatus(UpdateWalletTransStatusReqVo reqVo);




    Map<String,List<GetWalletRechargeRespVo>> queryRechagreList(List<Long>  walletIds);


    /**
     * 查询转账记录
     * @param reqVo
     * @param isImport 是否导入（导入时不做金额判断，补录时金额只能是正整数，导入时不做判断）
     * @return
     */
    EnterOrderTransferRecordRespVo queryTransferInfo(QueryTxWalletTransReqVo reqVo, boolean isImport);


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
    Boolean saveTransRecord(QueryTxWalletTransReqVo param, boolean isImport);


    /**
     * 执行保存
     * @param transferRecord 转账记录
     * @param param 入参
     */
    void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, QueryTxWalletTransReqVo param);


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
    Page<EnterXhsOrderTransferRecordRespVo> supplementPage(TxWalletSupplementOceanPageReqVo param);




    Page<WalletTransRecordRespVo> findPage(
            Long corporateId, Integer pageIndex, Integer pageSize,
            Integer tranType,Integer tranStatus, Date tranStartTime,
            Date tranEndTime, String custId, String tranInWalletName,
            String tranOutWalletName,String transNo,Integer orderType);

}

package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/1/7 14:28
 * @description: 手动补单接口返回
 */
@Data
public class EnterOrderRespVo {

    /**
     * 交易类型 {@link TransferTypeEnum}
     * 充值（代理商账户转账到客户广告账户）
     * 退款（客户广告账户转账到代理商账户）
     * 转账（客户广告账户A转账到客户广告账户B）
     */
    private Integer type;

    /**
     * 转账单号
     */
    private String transferSerial;

    /**
     * 数据列表
     */
    private List<EnterOrderTransferRecordRespVo> transferRecordList;

    /**
     * 错误提示类型 1.未查询到该转账编号的交易记录  2.交易单已录入
     */
    private Integer errorType;
}

package com.semple.manager.base.service.ocean;

import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.bean.ocean.CustomerReserveAcctTranDetail;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/6/9 16:58
 * @description: 小红书资金计算类
 */
public interface ReserveAcctCalculateService {

    /**
     * 退款场景（资金账户加钱）
     * @param id 资金账户ID
     * @param amount 交易金额
     * @param transNo 交易编号
     * @param tranType 交易类型{@link ReserveTranType}
     */
    CustomerReserveAcct incrTotalAmount(String id, BigDecimal amount, String transNo, String tranType);

    /**
     * 充值场景（资金账户扣钱）
     * @param id 资金账户ID
     * @param amount 交易金额
     * @param transNo 交易编号
     * @param tranType 交易类型{@link ReserveTranType}
     * @param isFreeze 是否冻结场景 非冻结场景计算时不考虑冻结金额释放问题
     */
    CustomerReserveAcct reduceTotalAmount(String id, BigDecimal amount, String transNo, String tranType, boolean isFreeze);

    /**
     * 构建明细
     * @param customerReserveAcct 资金账户
     * @param amount 交易金额 这里需要区分正负，扣款负数，加款正数
     * @param transNo 交易编号
     * @param tranType 交易类型{@link ReserveTranType}
     */
    CustomerReserveAcctTranDetail buildTranDetail(CustomerReserveAcct customerReserveAcct, BigDecimal amount, String transNo, String tranType, String explain);

    /**
     * 冻结（交易失败解冻也可以用这个，金额传负数）
     * @param id 资金账户ID
     * @param amount 冻结金额
     * @param transNo 交易编号
     * @param tranType 交易类型{@link ReserveTranType}
     * @param hasDetail 是否生成冻结详情
     */
    Integer toFrozen(String id, BigDecimal amount, String transNo, String tranType, boolean hasDetail);

    /**
     * 解冻金额（带解冻明细）
     * @param id 资金账户ID
     * @param amount 解冻金额
     * @param transNo 交易编号
     * @param tranType 交易类型{@link ReserveTranType}
     */
    Integer toThaw(String id, BigDecimal amount, String transNo, String tranType);

    /**
     * 账户有效金额（总金额（备-垫-冻）+垫款额度）
     * @param id 资金账户ID
     * @return
     */
    GetReserveAmoutRespVo getActualEffectiveAmount(String id);

}

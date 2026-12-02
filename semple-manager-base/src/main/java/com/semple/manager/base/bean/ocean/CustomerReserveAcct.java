package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName CustomerReserveAcct
 * @Description 客户备款账户
 * @Author aofaming
 * @Date 2024/7/26 11:09
 * @Version 1.0
 */
@Data
public class CustomerReserveAcct extends BaseEntity {


    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**所属客户**/
    private String custId;

    /**备款账户名称**/
    private String name;

    /**
     * 备款账户金额 (页面显示时需要减去冻结金额，资金变更记录里也要加相同逻辑)
     */
    private BigDecimal reserveAmount;
    /**垫款已用金额**/
    private BigDecimal usedAdvancesAmount;

    /**备款账户冻结金额**/
    private BigDecimal frozenAmount;

    /**打款账户类型**/
    private String businessType;

    /**版本号**/
    @Version
    private Integer version;

    /**
     * 获取实际备款 = 备款 - 冻结
     * @return
     */
    @Deprecated
    public BigDecimal getActualReserveAmount(){
        return reserveAmount.subtract(frozenAmount);
    }

    /**
     * 获取实际可用余额 = 备款 - 垫款 - 冻结
     * @return
     */
    public BigDecimal getActualAvailableAmount(){
        return reserveAmount.subtract(usedAdvancesAmount).subtract(frozenAmount);
    }

    /**
     * 计算实际可用备款 = 备款 - 垫款
     * @return
     */
    public BigDecimal getAvailableReserveAmount() {
        return reserveAmount.subtract(usedAdvancesAmount);
    }

    /**
     * 明细——备款余额 实际可用余额>0时为获取实际可用余额，小于0时为0
     * @return
     */
    public BigDecimal getDetailReserveAmount() {
        BigDecimal actualAvailableAmount = getActualAvailableAmount();
        return actualAvailableAmount.compareTo(BigDecimal.ZERO) >= 0 ? actualAvailableAmount : BigDecimal.ZERO;
    }

    /**
     * 仅用作明细场景，（明细的可用余额不需要扣减冻结金额）
     * @return
     */
    public BigDecimal getDetailReserveAmountByDetail() {
        BigDecimal actualAvailableAmount = getAvailableReserveAmount();
        return actualAvailableAmount.compareTo(BigDecimal.ZERO) >= 0 ? actualAvailableAmount : BigDecimal.ZERO;
    }

    /**
     * 明细——垫款金额 实际可用余额>0时为0，小于0时为为获取实际可用余额
     * @return
     */
    public BigDecimal getDetailUsedAdvancesAmount() {
        BigDecimal actualAvailableAmount = getActualAvailableAmount();
        return actualAvailableAmount.compareTo(BigDecimal.ZERO) >= 0 ? BigDecimal.ZERO : actualAvailableAmount.negate();
    }

    /**
     * 仅用作明细场景，（明细的可用余额不需要扣减冻结金额）
     * @return
     */
    public BigDecimal getDetailUsedAdvancesAmountByDetail() {
        BigDecimal actualAvailableAmount = getAvailableReserveAmount();
        return actualAvailableAmount.compareTo(BigDecimal.ZERO) >= 0 ? BigDecimal.ZERO : actualAvailableAmount.negate();
    }
}

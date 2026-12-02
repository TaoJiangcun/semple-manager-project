package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ExportCustomerReserveAcctVo implements Serializable {


    /**
     * 账户名称
     */
    @ExcelColumn(value = 0, title = "账户名称")
    private String name;

    @ExcelColumn(value = 1, title = "账户号")
    private String id;

    @ExcelColumn(value = 2, title = "总资产")
    private BigDecimal totalAmount;

    /**
     * 可用余额
     */
    @ExcelColumn(value = 3, title = "可用余额")
    private BigDecimal availableAmount;


    // 备款金额
    @ExcelColumn(value = 4, title = "备款金额")
    private BigDecimal reserveAmount;


    // 已用垫款金额
    @ExcelColumn(value = 5, title = "垫款金额")
    private BigDecimal usedAdvancesAmount;


    // 已用垫款金额
    @ExcelColumn(value = 6, title = "冻结金额")
    private BigDecimal frozenAmount;


    /**所属客户名称**/
    @ExcelColumn(value = 7, title = "创建人")
    private String createBy;


}

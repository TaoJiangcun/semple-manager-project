package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * @ClassName CustomerPayAcct
 * @Description 客户打款账户
 * @Author aofaming
 * @Date 2024/7/26 11:05
 * @Version 1.0
 */
@Data
public class CustomerPayAcct extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**所属客户**/
    private String custId;

    /**所属备款账户**/
    private String reserveFundId;

    /**打款账户类型**/
    private String businessType;

    /**打款账户名称**/
    private String name;

    /**银行卡卡号**/
    private String bankNo;

    /**银行卡名称***/
    private String bankName;

    /**开户行行号**/
    private String bankCode;
}

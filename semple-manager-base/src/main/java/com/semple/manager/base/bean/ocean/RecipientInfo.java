package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className PaymentInfo
 * @date 2024/7/4
 * @description 收款银行卡信息
 */
@Data
public class RecipientInfo extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long corporateId;

    // 收款账户名称
    private String receiptName;

    // 账户类型
    private String accountTypeCode;

    // 收款账号
    private String bankCardNum;

    // 开户行
    private String openingBank;

    // 开户行号
    private String openingBankNum;

    //开户行所属银行
    private String openingBankCode;

    // 收件邮箱
    private String inbox;

    // 邮箱密码
    private String emailPassword;

    // 负责人id
    private String headId;

    // 收款账户对应token值
    private String comToken;
}

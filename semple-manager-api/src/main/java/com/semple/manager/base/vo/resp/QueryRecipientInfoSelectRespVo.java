package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryRecipientInfoSelectRespVo
 * @date 2024/9/9
 * @description 收款账户选择器返回值
 */
@Data
public class QueryRecipientInfoSelectRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 收款账户名称
    private String receiptName;
    // 收款账号
    private String bankCardNum;

    private String openingBankCode;

    private String openingBankName;

    private String accountTypeCode;

    private String openingBank;

    // 资金账户
    private String reserveName;

}

package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className RecipientInfoRespVo
 * @date 2024/7/4
 * @description 收款账户返回值
 */
@Data
public class QueryRecipientInfoRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 收款账户全称
    private String receiptName;

    // 银行卡类型
    private String accountTypeCode;
    private String accountTypeDesc;

    // 银行卡号
    private String bankCardNum;


    // 开户行
    private String openingBank;

    // 开户行号
    private String openingBankNum;

    private String openingBankCode;

    private String openingBankName;

    // 收件邮箱
    private String inbox;

    // 邮箱密码
    private String emailPassword;

    // 负责人id
    private List<Map<String,String>> headList;
    private String headId;
    private String headName;
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;

}

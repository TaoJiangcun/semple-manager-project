package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddRecipientInfoReqVo
 * @date 2024/8/13
 * @description TODO
 */
@Data
public class AddRecipientInfoReqVo implements Serializable {
    // 收款账户名称
    @NotBlank(message = "收款账户名称不可为空")
    private String receiptName;

    // 账户类型
    @NotBlank(message = "账户类型不可为空")
    private String accountTypeCode;

    // 收款账号
    @NotBlank(message = "收款账号不可为空")
    private String bankCardNum;

    // 开户行
    @NotBlank(message = "开户行不可为空")
    private String openingBank;

    // 开户行号
    private String openingBankNum;

    // 收件邮箱
    private String inbox;

    // 邮箱密码
    private String emailPassword;

    //开户行所属银行code
    private String openingBankCode;

    // 负责人id
    private String headId;

    private List<String> headList;
    List<AddRecipientAgentReqVo> recipientAgentList;

    // 收款账户到账提醒
    List<AddRecipientReceivedNotificationReqVo> recipientReceivedNotificationList;
}

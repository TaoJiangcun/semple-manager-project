package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className RecipientInfoSendFeiShuReqVo
 * @date 2024/9/12
 * @description 收款账户飞书通知负责人接口参数
 */
@Data
public class RecipientInfoSendFeiShuReqVo implements Serializable {
    @NotBlank(message = "收款卡号不能为空")
    private String bankCardNum;

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "消息内容不能为空")
    private String message;
}

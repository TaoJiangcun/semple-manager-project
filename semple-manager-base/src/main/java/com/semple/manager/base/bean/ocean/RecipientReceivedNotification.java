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
 * @description 收款到账通知
 */
@Data
public class RecipientReceivedNotification extends BaseEntity implements Serializable {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long recipientInfoId;

    /**
     * 收款通知接收人
     */
    private String messageRecipient;

    /**
     * 消息接收内容类型
     */
    private String messageRecipientContentType;
}

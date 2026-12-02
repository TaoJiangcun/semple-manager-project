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
 * @className AddMessageGroupInfoReqVo
 * @date 2024/9/5
 * @description 群消息信息添加请求参数
 */
@Data
public class AddMessageGroupInfoReqVo implements Serializable {
    private Long id;
    @NotBlank(message = "群消息类型不能为空")
    private String messageTypeName;
    private String groupName;
    private String groupId;

    /**
     * 对私打款审核提醒配置
     */
    private PrivatePayMsgConfigReqVo privatePayMsgConfig;
    //未申诉预警提醒
    List<AppealReminderMessageReqVo> appealReminderMessages;


    /****
     * 账户余额不足提醒配置
     */
    OceanBalanceMsgReqVo oceanBalanceMsg;
}

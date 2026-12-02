package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author zengzhewen
 * @date 2025/3/31 18:20
 * @description: 对私打款消息通知配置
 */
@Data
public class PrivatePayMsgConfigReqVo implements Serializable {
    /**
     * 从当日开始算，往后几天，当日算第1天
     */
    private Integer day;

    /**
     * 时间（HH:mm）
     */
    private String timeStr;

    /**
     * 操作设置时间
     */
    private LocalDate setTingDay;
}

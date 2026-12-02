package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年09月01日 17:21
 * @description 小红书子账户信息
 */
@Data
public class XhsReportOfflineAccountRespVo {
    // 广告主id
    private Long advertiserId;

    private String time;
    // 推广消费金额
    private String fee;
}

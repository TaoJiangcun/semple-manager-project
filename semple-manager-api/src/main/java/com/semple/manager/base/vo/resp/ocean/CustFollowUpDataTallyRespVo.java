package com.semple.manager.base.vo.resp.ocean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zengzhewen
 * @date 2026/1/16 10:18
 * @description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustFollowUpDataTallyRespVo {

    /**
     * 用户名
     */
    private String userName;

    /**
     * 指标
     */
    private String quota;
}

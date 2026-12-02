package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年06月10日 13:55
 * @description 巨量查询账户累计积分
 */
@Data
public class OceanAdScoreTotalRespVo {
    // 广告主id
    private Long advertiserId;
    // 违规类型
    private String illegalType;
    // 积分年度
    private String year;
    //  积分
    private Integer score;
}

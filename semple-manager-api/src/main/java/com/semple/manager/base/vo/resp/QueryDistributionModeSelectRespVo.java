package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryDistributionModeSelectRespVo
 * @date 2024/9/10
 * @description 投放形式选择器返回信息
 */
@Data
public class QueryDistributionModeSelectRespVo implements Serializable {
    private Long distributionModeId;
    private String distributionModeName;
}

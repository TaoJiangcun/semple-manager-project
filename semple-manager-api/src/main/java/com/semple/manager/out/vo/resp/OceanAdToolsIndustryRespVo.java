package com.semple.manager.out.vo.resp;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.out.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className OceanToolsIndustryRespVo
 * @date 2024/7/24
 * @description 巨量广告行业信息返回值
 */
@Data
public class OceanAdToolsIndustryRespVo implements Serializable {
    // 行业id
    private String firstIndustryName;
    private String firstIndustryId;
    // 行业名称
    private String secondIndustryName;
    private String secondIndustryId;
}

package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryIndustryInfoRespVo
 * @date 2024/9/10
 * @description 行业信息返回值
 */
@Data
public class QueryIndustryInfoRespVo implements Serializable {
    private Long industryId;
    private String industryName;
}

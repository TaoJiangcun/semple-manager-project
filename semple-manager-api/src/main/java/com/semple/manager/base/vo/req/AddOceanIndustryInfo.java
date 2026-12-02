package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddOceanIndustryInfo
 * @date 2024/7/29
 * @description TODO
 */
@Data
public class AddOceanIndustryInfo implements Serializable {

    // 行业名称
    private String industryName;

    // 父行业id
    private Long pid;

    // 第三方平台id
    private String openIndustryId;
}

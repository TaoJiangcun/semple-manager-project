package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className OceanIndustryInfoRespVo
 * @date 2024/7/24
 * @description 行业信息返回对象
 */
@Data
public class OceanIndustryInfoRespVo implements Serializable {
    private Long id;

    private String industryName;

    // 父行业id
    private Long pid;

}

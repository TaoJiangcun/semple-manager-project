package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className OceanIndustryInfo
 * @date 2024/7/24
 * @description 巨量行业信息表
 */
@Data
public class OceanIndustryInfo extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 行业名称
    private String industryName;
    private String openIndustryId;

    // 父行业id
    private Long pid;
}

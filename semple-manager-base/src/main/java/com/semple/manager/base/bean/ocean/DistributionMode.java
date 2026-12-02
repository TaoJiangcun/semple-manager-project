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
 * @className DistributionMode
 * @date 2024/7/24
 * @description 投放形式
 */
@Data
public class DistributionMode extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 账户分类id
    private Long acctTypeId;

    // 投放形式名
    private String distributionModeName;
}

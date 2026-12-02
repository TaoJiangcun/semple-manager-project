package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * @ClassName PlatformInfo
 * @Description 平台参数
 * @Author aofaming
 * @Date 2024/7/8 17:32
 * @Version 1.0
 */
@Data
public class PlatformInfo extends BaseEntity {

    @TableId(type= IdType.ASSIGN_UUID)
    private String id;

    //平台名称
    private String platformName;

    //排序
    private Integer orderNum;
}

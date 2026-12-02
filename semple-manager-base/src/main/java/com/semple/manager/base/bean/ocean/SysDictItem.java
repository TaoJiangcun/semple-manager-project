package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName SysDictItem
 * @Description 字典数据表
 * @Author aofaming
 * @Date 2024/6/28 13:48
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysDictItem extends BaseEntity {

    //字典项ID
    @TableId(type = IdType.AUTO)
    private Integer dictItemId;

    //字典类型代码
    private String dictTypeCode;

    //字典项名称
    private String dictItemName;

    //字典项值
    private String dictItemValue;

    //排序
    private Integer sort;

    //备注
    private String remark;
}

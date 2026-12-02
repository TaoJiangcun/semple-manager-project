package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @ClassName OceanAcctApplyFiles
 * @Description 巨量开户开户关联文件表
 * @Author aofaming
 * @Date 2024/8/13 16:06
 * @Version 1.0
 */
@Data
public class OceanAcctApplyFiles extends BaseEntity {


    //id
    @TableId(type= IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //开户申请id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long applyId;

    //类型，1开户资质，2行业资质
    private String type;

    //文件地址
    private String fileUrl;
}

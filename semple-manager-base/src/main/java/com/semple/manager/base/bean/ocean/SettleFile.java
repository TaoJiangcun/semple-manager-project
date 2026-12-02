package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/****
 * @Description: 待运营结算文件
 * @Author: aofaming
 * @Date: 2025-08-06 14:05:07
 */
@Data
public class SettleFile extends BaseEntity{

    @TableId(type = IdType.AUTO)
    private Long id;

    // 结算id
    private String settleId;

    // 文件url
    private String fileUrl;
}

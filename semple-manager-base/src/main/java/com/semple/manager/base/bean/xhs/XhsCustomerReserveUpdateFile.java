package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/6/11 10:42
 * @description: 资金账户金额更新文件凭证mapper
 */
@Data
@TableName("xhs_customer_reserve_update_file")
public class XhsCustomerReserveUpdateFile {

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 更新记录id
     */
    private String updateRecordId;

    /**
     * 文件url
     */
    private String fileUrl;
}

package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年08月07日 10:20
 * @description
 */
@Data
public class TxAdvertiserAcctEditRecordDetail {
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserAcctEditRecordId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    private String advertiserName;

    /**
     * 更新前一级分类
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long beforeIndustryClassId;

    /**
     * 更新前客户ID
     */
    private String beforeCustId;

}

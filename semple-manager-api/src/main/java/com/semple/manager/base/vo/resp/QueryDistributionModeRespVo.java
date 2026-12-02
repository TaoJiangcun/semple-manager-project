package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className DistributionModeRespVo
 * @date 2024/7/26
 * @description 投放形式返回值
 */
@Data
public class QueryDistributionModeRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    private String agentName;

    // 账户分类id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    //账户分类名称
    private String acctTypeName;

    // 投放形式名
    private String distributionModeName;

    //创建人
    private String createBy;

    //创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}

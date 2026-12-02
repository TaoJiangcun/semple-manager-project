package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryAcctTypeInfoPageRespVo
 * @date 2024/9/9
 * @description 账户分类分页返回值
 */
@Data
public class QueryAcctTypeInfoPageRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;


    // 账户分类名称
    private String acctTypeName;

    // 账户id
    @NotBlank(message = "账户id不能为空")
    private String acctId;

    // 账户分类类型Code
    private String acctClassTypeId;

    // 账户分类类型描述
    private String acctClassTypeName;

    // 代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 代理商名称
    private String agentName;

    //生效中的行业分类统计
    private Long industryClassInfoCount;

    // 账户分类下投放形式统计
    private Long distributionModeCount;

    // 铆钉账户id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long fixedAcctId;
    // 铆钉账户名称
    private String fixedAcctName;

    //创建人
    private String createBy;

    //创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private String createTime;
}

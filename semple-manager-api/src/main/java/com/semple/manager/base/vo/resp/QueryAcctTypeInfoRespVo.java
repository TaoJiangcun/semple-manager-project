package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;

/**
 * @ClassName QueryAcctTypeInfoRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 19:09
 * @Version 1.0
 */
@Data
public class QueryAcctTypeInfoRespVo implements Serializable {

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

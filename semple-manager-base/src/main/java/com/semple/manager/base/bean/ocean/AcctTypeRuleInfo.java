package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className AccTypeRuleInfo
 * @date 2024/7/24
 * @description 行业分类规则信息
 */
@Data
public class AcctTypeRuleInfo extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 账户分类id
    @NotNull(message = "账户分类不能为空")
    private Long acctTypeId;

    // 规则名称
    @NotBlank(message = "规则名称不能为空")
    private String ruleName;

    // 生效状态编码
    private String effectiveStatusCode;

    // 是否立即生效
    @NotBlank(message = "是否立即生效不能为空")
    private String immediateEffectiveCode;

    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date effectiveTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

}

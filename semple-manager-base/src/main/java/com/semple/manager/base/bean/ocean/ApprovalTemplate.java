package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className ApprovalTemplate
 * @date 2024/8/5
 * @description 审批模版
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ApprovalTemplate extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long corporateId;

    // 审批模版类型
    @NotNull(message = "审批模版类型不能为空")
    private Long approvalTypeId;

    // 模版名称
    @NotBlank(message = "模版名称不能为空")
    private String templateName;

    // 飞书模版id
    @NotBlank(message = "模版id不能为空")
    private String templateCode;

    // 控件信息
    private String form;

    // 所属平台id
    @NotBlank(message = "所属平台id不能为空")
    private String platformId;

}

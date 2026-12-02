package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className ApprovalType
 * @date 2024/8/5
 * @description 审批类型
 */
@Data
public class ApprovalType extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 审批类型名
    @NotBlank(message = "审批类型名不能为空")
    private String approvalTypeName;

    // 审批控件信息
    @NotBlank(message = "审批控件信息不能为空")
    private String form;

    // 所属平台id
    @NotBlank(message = "所属平台id不能为空")
    private String platformId;

}

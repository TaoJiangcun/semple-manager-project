package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className RebateUpdateApprovalDetail
 * @date 2024/8/19
 * @description TODO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RebateUpdateApprovalDetail extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long rebateUpdateApprovalId;

    private Long rebateInfoId;
}

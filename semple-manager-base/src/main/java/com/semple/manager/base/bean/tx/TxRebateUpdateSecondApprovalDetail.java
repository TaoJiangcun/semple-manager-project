package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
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
public class TxRebateUpdateSecondApprovalDetail extends BaseEntity implements Serializable {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long rebateUpdateApprovalId;

    private Long rebateInfoId;
}

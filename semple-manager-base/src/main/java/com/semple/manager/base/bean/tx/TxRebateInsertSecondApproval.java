package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className RebateApproval
 * @date 2024/8/16
 * @description 二代返点审批
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxRebateInsertSecondApproval extends BaseEntity implements Serializable {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long corporateId;

    private Long agentId;

    // 申请人
    private String applicantId;


    private Integer effectiveType;

    private Date effectiveTime;

    private String approvalCode;

    private String approvalStatusCode;
}

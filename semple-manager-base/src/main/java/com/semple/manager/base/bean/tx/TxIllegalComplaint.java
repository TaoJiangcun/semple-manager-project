package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年12月02日 11:06
 * @description 违规申述记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxIllegalComplaint extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long corporateId;

    private String custId;
    // 违规单id
    private  String  illegalOrderId;
    // 广告账号id
    private Long advertiserAccountId;
    // 广告主名称
    private String advertiserName;
    // 处罚动作
    private Integer actionType;
    // 违规时间
    private Date illegalTime;
    // 违规等级
    private Integer illegalLevel;
    // 处罚原因
    private String illegalReason;
    // 申述状态   AUDIT_PENDING 待审核 AUDIT_REJECT 审核拒绝 AUDIT_PASS 审核通过
    private String complaintStatus;
    // 驳回原因
    private String rejectReason;
    // 驳回凭证 URL 列表
    private String rejectEvidenceList;
}

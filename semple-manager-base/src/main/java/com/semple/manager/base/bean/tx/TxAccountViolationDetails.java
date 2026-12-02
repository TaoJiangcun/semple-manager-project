package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年12月02日 10:15
 * @description 腾讯账户违规明细
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxAccountViolationDetails extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long corporateId;
    // 腾讯违规单id
    private String orderId;
    // 账户id
    private Long uid;

    //  公司名称
    private String companyName;

    private String custId;

    // 违规 TID
    private String tid;

    // 违规 DCID
    private String dcid;

    // 违规时间
    private Date illegalTime;
    // 违规节点/对象
    private String newIllegalObj;
    // 账户处罚动作
    private Integer actionType;

    // 处罚比例
    private Integer punishRatio;

    // 处罚金额
    private Integer punishMoney;

    // 保证金扣罚单号
    private Integer deductId;

    // 扣除保证金金额
    private Integer deductMoney;

    // 处罚时间，如 2025-08-01 18:01:07
    private Date pushTime;

    // 处罚等级
    private Integer level;
    //处罚原因
    private String reason;

    // 处罚场景
    private String illegalScene;

    // 处罚凭证列表
    private String certificateList;

}

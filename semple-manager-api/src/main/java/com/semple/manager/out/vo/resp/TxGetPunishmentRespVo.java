package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年12月01日 15:04
 * @description 腾旭违规账户处罚
 */
@Data
public class TxGetPunishmentRespVo {
    // 违规单id
    private String orderId;

    // 账户id
    private Long uid;

    //  公司名称
    private String companyName;

    // 违规 TID
    private String tid;

    // 违规 DCID
    private String dcid;

    // 违规时间
    private String illegalTime;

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
    private String createTime;

    // 处罚等级
    private Integer level;

    //处罚原因
    private String reason;

    // 处罚场景
    private String illegalScene;

    // 处罚凭证列表
    private List<String> certificateList;
}

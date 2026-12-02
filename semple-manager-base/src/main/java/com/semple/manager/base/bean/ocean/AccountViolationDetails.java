package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年06月13日 10:32
 * @description 账户违规素材明细
 */
@Data
public class AccountViolationDetails {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    // '违规单Id'
    private Long eventId;
    // 广告id
    private Long adId;
    // 素材id
    private String materialId;
    // 违规素材链接
    private String materialUrl;
    // 素材url跟更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date materialUrlUpdateTime;
    // 素材文件名称
    private String materialFilename;
    // 违规类型
    private Integer illegalType;
    // 申述状态
    private Integer status;
    // 违规原因
    private String reason;
    // 违规证据截图
    private String violationEvidenceImg;
    // 扣除分值
    private BigDecimal score;
    // 推送时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date pushTime;
    // 备注
    private String remarks;
    // 广告主id
    private Long advertiserId;

    private Long corporateId;
    private Long agentId;
    @TableField(exist = false)
    private String businessLine;
    @TableLogic
    private Integer deleted;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}

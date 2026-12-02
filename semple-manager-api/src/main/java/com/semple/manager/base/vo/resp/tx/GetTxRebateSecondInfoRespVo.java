package com.semple.manager.base.vo.resp.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInfo
 * @date 2024/7/2
 * @description 腾讯二代返点
 */

@Data
public class GetTxRebateSecondInfoRespVo implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 代理商code
    private Long agentId;

    // 行业分类code
    private Long industryClassId;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点类型id
    private Long rebateTypeId;


    // 生效状态
    private String effectiveStatusCode;

    // 生效时间
    private Date effectiveTime;

    // 结束时间
    private Date endTime;
}
package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

/**
 * @author feilong
 * @date 2025年06月24日 14:52
 * @description
 */
@Data
public class QueryHistoryRebateInfoExportReqVo {
    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 广告账户id
     */
    private Long advertiserId;

    /**
     * 返点生效时间（格式yyyy-MM-dd）
     */
    private String startTime;

    /**
     * 返点生效时间（格式yyyy-MM-dd）
     */
    private String endTime;

    private Integer pageIndex;
    private Integer pageSize;

    /**
     * 查询类型
     * 1:指定广告账户id（单个）
     * 2:指定custId和agentId，不能2个都为空
     * 3:指定多广告账户id（换行输入）
     */
    private Integer queryType;

    /**
     * 客户id
     */
    private String custId;

    /**
     * 代理商id
     */
    private Long agentId;

    /**
     * 广告账户id 通过\n换行
     */
    private String advertiserIdStr;

    @JsonIgnore
    private List<Long> advertiserIdList;
}

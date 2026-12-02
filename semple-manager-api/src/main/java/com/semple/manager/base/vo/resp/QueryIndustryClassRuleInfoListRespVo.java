package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryIndustryClassRuleInfoListRespVo
 * @date 2024/8/9
 * @description 行业分类规则返回值
 */
@Data
public class QueryIndustryClassRuleInfoListRespVo implements Serializable {
    private List<QueryIndustryClassRuleVRespList> industryClassRuleInfoList;
    //行业分类id
    private Long industryClassId;
    //行业分类名称
    private String industryClassName;
    //账户分类规则id
    private Long acctTypeRuleId;
    private List<QueryIndustryClassRuleInfoRespVo> industryClassRuleInfoRespVoList;
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date updateTime;
}

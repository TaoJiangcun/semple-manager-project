package com.semple.manager.out.vo.req;

import lombok.Data;

/**
 * @ClassName: AccoutParameterVo
 * @Description: 账户参数Vo
 * @Author: qinjing
 * @Date:2024/4/2 14:06
 * @Version: 1.0
 */
@Data
public class AccoutParameterVo {
    //客户名称
    private String customerName;
    //账户Id
    private String advertiserId;
    //开始时间
    private String startTime;
    //结束时间
    private String endTime;
    //区分客户和账户, client是客户，其他的都是账户
    private String distinguish;
    private String pageNum;
    private String pageSize;


}

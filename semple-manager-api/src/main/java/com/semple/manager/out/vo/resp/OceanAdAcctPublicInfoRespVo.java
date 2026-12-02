package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author longfei
 * @classname OceanAdAcctPublicInfoRespVo
 * @date 2024-09-26 15:35
 * @description 巨量广告公开信息返回
 */
@Data
public class OceanAdAcctPublicInfoRespVo {
    // 账户id
    public String id;
    // 账户名称
    public String name;
    // 公司名
    public String company;
    // 一级行业名
    public String firstIndustryName;
    // 二级行业名
    public String secondIndustryName;
}

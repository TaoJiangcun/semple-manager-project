package com.semple.manager.base.vo.resp.ocean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zengzhewen
 * @date 2026/4/3 15:29
 * @description: 合同数量
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContractCountRespVo {

    /**
     * 公司名称（多个 用逗号隔开）
     */
    private String companyName;

    /**
     * 合同数量
     */
    private Long num;
}

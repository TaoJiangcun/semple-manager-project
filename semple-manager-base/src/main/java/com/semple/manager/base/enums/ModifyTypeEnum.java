package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import com.semple.manager.base.bean.vo.ColumnInfoVo;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/5/27 11:31
 * @description: 修改类型
 */
@Getter
@AllArgsConstructor
public enum ModifyTypeEnum {

    PRIVATE_MODIFY(1, "对私打款修改", new ArrayList<ColumnInfoVo>() {{
        add(new ColumnInfoVo("payAcctName", "打款人", false, String.class));
        add(new ColumnInfoVo("payAmount", "打款金额", false, BigDecimal.class));
        add(new ColumnInfoVo("collectAcctName", "收款账户", false, String.class));
        add(new ColumnInfoVo("collectAcctNo", "收款账号", false, String.class));
        add(new ColumnInfoVo("payScreenshot", "打款凭证", true, String.class));
        add(new ColumnInfoVo("receivedTime", "打款时间", false, Date.class));
    }}),

    ADVACCTINFO(2, "广告账户修改", new ArrayList<ColumnInfoVo>() {{
        add(new ColumnInfoVo("custId", "所属客户", false, String.class));
        add(new ColumnInfoVo("systemTagId", "系统标签", false, Long.class));
        add(new ColumnInfoVo("advertiserSubject", "账户主体", false, String.class));
        add(new ColumnInfoVo("advertiserName", "账户名称", false, String.class));
        add(new ColumnInfoVo("acctTypeId", "账户分类", false, Long.class));
        add(new ColumnInfoVo("distributionModeId", "投放形式", false, Long.class));
        add(new ColumnInfoVo("firstIndustryId", "一级行业", false, Long.class));
        add(new ColumnInfoVo("secondIndustryId", "二级行业", false, Long.class));
    }}),


    PUBLIC_MODIFY(3, "对公打款修改", new ArrayList<ColumnInfoVo>() {{
        add(new ColumnInfoVo("custId", "所属客户", false, String.class));
        add(new ColumnInfoVo("payAcctName", "打款账户", false, String.class));
        add(new ColumnInfoVo("payAcctNo", "打款账号", false, String.class));
        add(new ColumnInfoVo("collectAcctName", "收款账户", false, String.class));
        add(new ColumnInfoVo("collectAcctNo", "收款账号", false, String.class));
        add(new ColumnInfoVo("payAmount", "打款金额", false, BigDecimal.class));
        add(new ColumnInfoVo("receivedTime", "到账时间", false, String.class));
    }});




    private Integer type;
    private String name;
    private List<ColumnInfoVo> columnInfoVoList;

    public static ModifyTypeEnum getByType(Integer type) {
        for (ModifyTypeEnum value : ModifyTypeEnum.values()) {
            if (ObjectUtil.equal(value.getType(), type)) {
                return value;
            }
        }
        return null;
    }
}

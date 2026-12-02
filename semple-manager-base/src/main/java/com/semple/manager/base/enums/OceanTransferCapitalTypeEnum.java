package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zengzhewen
 * @date 2025/1/7 14:19
 * @description: 巨量-查询转账单信息_转账资金类型
 */
@Getter
@AllArgsConstructor
public enum OceanTransferCapitalTypeEnum {

    CREDIT_BIDDING("CREDIT_BIDDING","授信竞价"),
    CREDIT_BRAND("CREDIT_BRAND","授信品牌"),
    CREDIT_GENERAL("CREDIT_GENERAL","授信通用"),
    PREPAY_BIDDING("PREPAY_BIDDING","预付竞价"),
    PREPAY_BRAND("PREPAY_BRAND","预付品牌"),
    PREPAY_GENERAL("PREPAY_GENERAL","预付通用");

    private String type;
    private String name;

    public static OceanTransferCapitalTypeEnum getByType(String type) {
        for (OceanTransferCapitalTypeEnum value : OceanTransferCapitalTypeEnum.values()) {
            if (ObjectUtil.equals(value.type, type)) {
                return value;
            }
        }
        return null;
    }

    public static OceanTransferCapitalTypeEnum getByName(String name) {
        for (OceanTransferCapitalTypeEnum value : OceanTransferCapitalTypeEnum.values()) {
            if (ObjectUtil.equals(value.name, name)) {
                return value;
            }
        }
        return null;
    }
}

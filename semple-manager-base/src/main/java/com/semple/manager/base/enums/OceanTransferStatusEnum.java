package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zengzhewen
 * @date 2025/1/7 14:14
 * @description: 巨量-查询转账单信息_转账状态
 */
@Getter
@AllArgsConstructor
public enum OceanTransferStatusEnum {

    NO_TRANSFER("NO_TRANSFER","未转账"),
    TRANSFER_FAILED("TRANSFER_FAILED","转账失败"),
    TRANSFER_ING("TRANSFER_ING","转账中"),
    TRANSFER_PART("TRANSFER_PART","转账部分成功"),
    TRANSFER_SUCCESS("TRANSFER_SUCCESS","转账成功");

    private String type;
    private String name;

    public static OceanTransferStatusEnum getByType(String type) {
        for (OceanTransferStatusEnum value : OceanTransferStatusEnum.values()) {
            if (ObjectUtil.equals(value.type, type)) {
                return value;
            }
        }
        return null;
    }
}

package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author longfei
 * @classname InvoiceDetailEnum
 * @date 2024-11-15 16:42
 * @description TODO
 */
@AllArgsConstructor
@Getter
public enum InvoiceDetailEnum {

    INFO_SERVICE_FEE_INFO_SERVICE(1, "信息技术服务-信息服务费"),
    INFO_SERVICE_FEE_SERVICE_FEE(2, "信息技术服务-服务费"),
    INFO_SERVICE_FEE_TECH_SERVICE_FEE(3, "信息技术服务-技术服务费"),
    INFO_SERVICE_FEE_TECH_DEV_SERVICE_FEE(4, "信息技术服务-技术开发服务费"),
    MODERN_SERVER_INFO_SERVICE(5,"现代服务-信息服务费"),
    MODERN_SERVER_SERVICE_FEE(6,"现代服务-服务费"),
    MODERN_SERVER_TECH_DEV_SERVICE_FEE(7,"现代服务-技术开发服务费"),
    MODERN_SERVER_TECH_SERVICE_FEE(8,"现代服务-技术服务费"),
    MODERN_SERVER_PROMOTION_SERVICE_FEE(9,"现代服务-推广服务费"),
    AD_SERVICE_PUBLISH_FEE(10, "广告服务-广告发布费"),
    AD_SERVICE_PROMOTION_FEE(11, "广告服务-广告推广费"),
    AD_AGENCY_SERVICE_AD_FEE(12, "广告代理服务-广告费"),
    MODERN_SERVER_PROMOTION_FEE(13,"现代服务-推广费"),
    AD_SERVICE_SERVICE_FEE(14, "广告服务-服务费"),
    AD_SERVICE_AD_FEE(15, "广告服务-广告费"),
    AD_SERVICE_AD_SERVICE_FEE(16, "广告服务-广告服务费"),
    INFO_SYSTEM_SERVICE_INFO_SERVICE_FEE(17, "信息系统服务*信息服务费"),
    INFO_SYSTEM_SERVICE_DEV_SERVICE_FEE(18, "信息系统服务*技术服务费"),
    AD_AGENCY_SERVICE_AD_PUBLISH_FEE(19, "广告代理服务*广告发布费");
    private final int code;
    private final String value;

    public static InvoiceDetailEnum getByCode(Integer code) {
        for (InvoiceDetailEnum value : InvoiceDetailEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}

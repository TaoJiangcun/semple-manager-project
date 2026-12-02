package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

 /**
   * @author feilong
   * @date 2025/12/11 9:52
   * @description 小红书运营类型枚举
   */
@AllArgsConstructor
@Getter
public enum XhsOperationTypeEnum {
     TRAFFIC_ACQUISITION(1, "收量"),
     AGENCY_OPERATION(2, "代运营");

     private Integer code;
     private String value;

     public static XhsOperationTypeEnum getByCode(Integer code) {
         for (XhsOperationTypeEnum value : XhsOperationTypeEnum.values()) {
             if (ObjectUtil.equal(value.code, code)) {
                 return value;
             }
         }
         return null;
     }
}

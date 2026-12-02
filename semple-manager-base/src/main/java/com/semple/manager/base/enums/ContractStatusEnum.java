package com.semple.manager.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
 /**
   * @author feilong
   * @date 2025/11/19 15:00
   * @description 合同状态枚举
   */
@Getter
@AllArgsConstructor
public enum ContractStatusEnum {

     PENDING_APPROVAL(1,"审批中"),
     PENDING_EFFECTIVE(2,"待生效"),
     INEFFECTIVE(3,"生效中"),
     ABOUTTO_EXPIRE(4,"即将到期"),
     EXPIRTED(5,"已失效"),
     ENDPARTNERSHIP(6,"终止合作");
     private Integer code;
     private String value;

     public static ContractStatusEnum getByCode(Integer code) {
         for (ContractStatusEnum value : ContractStatusEnum.values()) {
             if (value.code.equals( code)) {
                 return value;
             }
         }
         return null;
     }
}

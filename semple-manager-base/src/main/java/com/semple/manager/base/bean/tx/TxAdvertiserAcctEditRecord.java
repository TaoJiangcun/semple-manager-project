package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2025年08月07日 10:17
 * @description 广告账户批量编辑记录表
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxAdvertiserAcctEditRecord extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long agentId;

    private String custId;

    // 编辑内容 json字符串
    private String editContent;

    private  Integer editTotal;
    private Integer status;

}

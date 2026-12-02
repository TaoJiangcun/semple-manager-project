package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className AcctTypeClassInfo
 * @date 2024/8/12
 * @description 账户分类类型
 */
@Data
public class AcctTypeClassInfo extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String platformId;

    private String acctTypeClassName;
}

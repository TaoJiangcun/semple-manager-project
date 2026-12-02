package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

@Data
public class WechatXbotChangeFailRecord  extends BaseEntity implements Serializable {


    @TableId(type = IdType.AUTO)
    private Long id;

    private Long xbotId;

    private Long recordId;

    private String groupId;

    private String failType;
}

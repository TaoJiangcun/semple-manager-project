package com.semple.manager.data.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

@Data
public class OneStopAuthAcct implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String oneStopAuthAcct;

    private String addTime;

    private String platform;
}

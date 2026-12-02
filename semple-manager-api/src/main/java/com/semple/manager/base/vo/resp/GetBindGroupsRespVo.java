package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;

@Data
public class GetBindGroupsRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String groupId;

    private String groupName;

    private String bindTime;

    private String custName;
}

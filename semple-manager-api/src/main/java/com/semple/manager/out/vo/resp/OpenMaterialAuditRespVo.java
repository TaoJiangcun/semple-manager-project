package com.semple.manager.out.vo.resp;

import lombok.Data;

@Data
public class OpenMaterialAuditRespVo implements java.io.Serializable{

    private static final long serialVersionUID = 1L;

    private Integer code;

    private String message;

    private OpeanMaterialAuditResutRespVo data;
}

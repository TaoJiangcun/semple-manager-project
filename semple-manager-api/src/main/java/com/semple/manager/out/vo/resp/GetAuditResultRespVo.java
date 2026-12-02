package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;


@Data
public class GetAuditResultRespVo implements Serializable {

    private int code;

    private String message;

    private AuditResultRespVo data;
}

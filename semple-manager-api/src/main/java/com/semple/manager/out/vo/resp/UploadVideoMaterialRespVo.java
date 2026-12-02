package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class UploadVideoMaterialRespVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private int code;

    private String message;

    private VideoInfoRespVo videoInfo;
}

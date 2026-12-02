package com.semple.manager.out.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ImgUploadRespVo
 * @Description 上传图片返回vo
 * @Author aofaming
 * @Date 2024/2/23 10:18
 * @Version 1.0
 */
@Data
public class ImgUploadRespVo implements Serializable {

    private String id;

    private Integer size;

    private Integer width;

    private Integer height;

    private String url;

    private String format;

    private String signature;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long materialId;
}

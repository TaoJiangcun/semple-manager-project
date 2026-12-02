package com.semple.manager.out.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName BatchVideoUploadReqVo
 * @Description 批量上传视频请求vo
 * @Author aofaming
 * @Date 2024/3/5 11:35
 * @Version 1.0
 */
@Data
public class BatchVideoUploadReqVo implements Serializable {

    /**用户ID**/
    @NotBlank(message = "用户ID不能为空")
    private String userId;


    private List<VideoUploadReqVo> list;
}

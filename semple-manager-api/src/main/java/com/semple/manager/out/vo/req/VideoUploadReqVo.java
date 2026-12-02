package com.semple.manager.out.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @ClassName VideoUploadReqVo
 * @Description 上传视频请求vo
 * @Author aofaming
 * @Date 2024/2/23 9:50
 * @Version 1.0
 */
@Data
public class VideoUploadReqVo  implements Serializable {



    /**广告主id**/
    @NotNull(message = "广告主ID不能为空")
    private Long advertiserId;

    /**代理商类型**/
    @NotBlank(message = "代理商类型不能为空")
    private String agentType;


    @NotBlank(message = "视频文件名称不能为空")
    private String filename;

    @NotBlank(message = "视频url地址不能为空")
    private String videoUrl;

    @NotBlank(message = "文件id")
    private String id;

}

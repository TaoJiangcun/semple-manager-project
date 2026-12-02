package com.semple.manager.out.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName PicUploadReqVo
 * @Description 上传图片请求参数vo
 * @Author aofaming
 * @Date 2024/2/23 10:04
 * @Version 1.0
 */
@Data
public class ImgUploadReqVo implements Serializable {



    /**广告主id**/
    @NotNull(message = "广告主ID不能为空")
    private Long advertiserId;


    /**代理商类型**/
    @NotBlank(message = "代理商类型不能为空")
    private String agentType;


    /**代理商类型**/
    @NotBlank(message = "图片url不能为空")
    private String imageUrl;

    /**代理商类型**/
    @NotBlank(message = "图片文件名不能为空")
    private String filename;

    @NotBlank(message = "文件id")
    private String id;
}

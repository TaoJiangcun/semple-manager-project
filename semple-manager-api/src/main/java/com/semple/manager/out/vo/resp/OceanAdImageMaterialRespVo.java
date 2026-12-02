package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年06月10日 17:12
 * @description
 */
@Data
public class OceanAdImageMaterialRespVo {
    // 图片ID
    private String imageId;

    // 素材id，即多合一报表中的素材id，一个素材唯一对应一个素材id
    private Long materialId;

    // 图片大小
    private Integer size;

    //图片宽度
    private Integer  width;

    // 图片高度
    private Integer height;

    // 图片预览地址，仅限同主体进行素材预览查看，若非同主体会返回“素材所属主体与开发者主体不一致无法获取URL”
    //链接仅做预览使用，预览链接有效期为1小时
    private String url;

    // 图片格式
    private String format;

    // 图片md5
    private String signature;

    // 素材的上传时间，格式："yyyy-mm-dd HH:MM:SS"
    private String createTime;

    // 素材的文件名
    private String filename;

    // 素材是否是aigc生成
    private Boolean aigc;
}

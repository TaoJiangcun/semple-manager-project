package com.semple.manager.out.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName DeleteVideoReqVo
 * @Description 批量删除视频素材请求vo
 * @Author aofaming
 * @Date 2024/2/28 14:20
 * @Version 1.0
 */
@Data
public class DeleteVideoReqVo implements Serializable {


    /**
     * 用户ID
     **/
    @NotBlank(message = "用户ID不能为空")
    private String userId;


    /**
     * 代理商类型
     **/
    @NotBlank(message = "代理商类型不能为空")
    private String agentType;

    @NotBlank(message = "广告主ID不能为空")
    private String advertiserId;

    private List<String> videoIdList;

    private List<Long>  materialIdList;
}

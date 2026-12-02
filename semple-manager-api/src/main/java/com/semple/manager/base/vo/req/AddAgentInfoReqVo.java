package com.semple.manager.base.vo.req;

import com.semple.manager.base.vo.req.xhs.XbotInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsAcctTypeInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsAppConfigInfoReqVo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName AddAgentInfoReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 19:39
 * @Version 1.0
 */
@Data
public class AddAgentInfoReqVo implements Serializable {

    //代理商名称
    @NotBlank(message = "代理商名称不能为空")
    private String agentName;

    // 代理商简称
    @NotBlank(message = "代理商简称不能为空")
    @Max(value = 20, message = "简称不能超过5个字符")
    private String shortName;

    //平台名称
    @NotBlank(message = "平台不能为空")
    private String platformId;

    //平台负责人
    @NotBlank(message = "平台负责人不能为空")
    private String responId;

    //代理商类型
    @NotNull(message = "代理商类型不能为空")
    private Integer agentType;

    /**
     * 配置信息
     */
    private List<AddAgentConfigReqVo> agentConfigList;

    /**
     * 小红书账号分类
     */
    private List<XhsAcctTypeInfoReqVo> xhsAcctTypeInfoReqVoList;

    /**
     * xbot机器人配置
     */
    private List<XbotInfoReqVo> xbotInfoReqVoList;

    /**
     * 小红书应用配置信息
     */
    private List<XhsAppConfigInfoReqVo> xhsAppConfigInfoReqVoList;

}

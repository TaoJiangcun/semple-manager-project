package com.semple.manager.base.vo.resp.xhs;

import com.semple.manager.base.vo.req.xhs.XbotInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsAcctTypeInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsAppConfigInfoReqVo;
import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/5/8 17:18
 * @description: 小红书个性化配置输出
 */
@Data
public class XhsPersonalityConfigRespVo {

    /**
     * xbot机器人列表
     */
    private List<XbotInfoReqVo> xbotInfoReqVoList;

    /**
     * 小红书账号类别
     */
    private List<XhsAcctTypeInfoReqVo> xhsAcctTypeInfoReqVoList;

    /**
     * 小红书app配置
     */
    private List<XhsAppConfigInfoReqVo> xhsAppConfigInfoReqVoList;
}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AgentConfigInfo;
import com.semple.manager.base.bean.xhs.XhsAppConfigInfo;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.base.vo.resp.GetCorporateAgentConfigRespVo;
import com.semple.manager.base.vo.resp.xhs.XbotInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsPersonalityConfigRespVo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface AgentConfigInfoService
 * @date 2024/7/29
 * @description 代理商配置信息service
 */
public interface AgentConfigInfoService extends IService<AgentConfigInfo> {

    /**
     * @author feilong
     * @description //分页获取代理商配置信息
     * @date  2024/7/29 下午2:48
     * @param pageIndex
     * @param pageSize
     * @param agentId
     * @return * @return {@link Page< AgentConfigInfoRespVo> }
     **/
    Page<AgentConfigInfoRespVo> findPage(Integer pageIndex, Integer pageSize, Long agentId);


    List<AgentConfigInfoRespVo> findList(Long agentId, String configTypeCode);


    /***
     * @author feilong
     * @description //根据ip,clientId获取微信机器人配置信息
     * @date  2024/8/14 上午10:29
     * @param ip
     * @param clientId
     * @return * @return {@link List<AgentConfigInfo> }
     **/
    List<AgentConfigInfoRespVo> getWechatRobotConfigInfo(String ip, Integer clientId);


    /**
     * 机器人配置
     * @param ip
     * @param clientId
     * @return
     */
    List<XbotInfoRespVo> getRobotConfig(String ip, Integer clientId);

    /**
     * 小红书个性化配置
     * @param agentId
     * @return
     */
    XhsPersonalityConfigRespVo getXhsPersonalityConfig(Long agentId);

    /**
     * 获取小红书app配置
     * @param agentId
     * @param configTypeCode
     * @return
     */
    XhsAppConfigInfo queryXhsAppConfig(Long agentId, String configTypeCode);

    AgentConfigInfo queryConfigInfo(Long agentId, String configTypeCode);


    /***
     * 获取公司的代理商配置
     * @param corporateIds
     * @return
     */
    List<GetCorporateAgentConfigRespVo>  getAgentConfigByCorporateId(List<Long> corporateIds);


    List<GetCorporateAgentConfigRespVo> getAgentConfigByAgentId(Long agentId,String acctTypeClassName);
}

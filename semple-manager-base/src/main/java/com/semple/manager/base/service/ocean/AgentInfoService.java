package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.vo.req.AddAgentConfigReqVo;
import com.semple.manager.base.vo.req.AddAgentInfoReqVo;
import com.semple.manager.base.vo.resp.QueryAgentInfoRespVo;

import java.util.List;

/**
 * @ClassName AgentInfoService
 * @Description 代理商信息service
 * @Author aofaming
 * @Date 2024/7/8 18:08
 * @Version 1.0
 */
public interface AgentInfoService extends IService<AgentInfo> {



    /***
     * @author feilong
     * @description //添加代理商和配置信息
     * @date  2024/7/29 下午2:02
     * @param addReqVo
     * @param userId
     * @return * @return {@link Integer }
     **/
    boolean add(AddAgentInfoReqVo addReqVo, Long corporateId, String userId);


    /**
     * 保存小红书配置（代理商账户信息、xbot、小红书应用配置）
     * @param addReqVo
     * @param agentId
     * @return
     */
    boolean addXhsConfig(AddAgentInfoReqVo addReqVo, Long agentId, String userId);

    /***
     *
     * @author aofaming
     * @date 2024/7/9 15:22

       * @return Integer
     */
    boolean updateById(Long id,AddAgentInfoReqVo reqVo, Long corporateId,String userId);

    /**
     * 编辑配置
     * @param agentConfigList
     * @param id
     * @param userId
     * @return
     */
    boolean changeAgentConfigInfo(List<AddAgentConfigReqVo> agentConfigList, AgentInfo agentInfo, String userId);

    /***
     * @author feilong
     * @description //获取代理商信息
     * @date  2024/7/29 下午2:23
     * @param id
     * @return * @return {@link QueryAgentInfoRespVo }
     **/
    QueryAgentInfoRespVo findById(Long id);

    /***
     * @author feilong
     * @description //分页获取全部代理商
     * @date  2024/7/29 下午2:11
     * @param pageIndex
     * @param pageSize
     * @param agentName
     * @return * @return {@link Page< QueryAgentInfoRespVo> }
     **/
    Page<QueryAgentInfoRespVo> findPage(Long corporateId,Integer pageIndex, Integer pageSize, String platformId, String agentName, Long agentId);

    /***
     * @author feilong
     * @description //获取全部代理商信息
     * @date  2024/8/22 下午2:17
     * @param platformId
     * @param agentName
     * @param agentId
     * @return * @return {@link List<QueryAgentInfoRespVo> }
     **/
    List<QueryAgentInfoRespVo> findList(Long corporateId,String platformId,String agentName,Long agentId, Integer agentType);


    /**
     * 查询指定公司下指定渠道的代理商id
     * @param corporateId 公司id
     * @param platformId 平台id GlobalConstant.PLATFORM_OCEAN_ID
     * @return
     */
    List<Long> queryAgentIdByCorporateIdAndPlatform(Long corporateId, String platformId);

    AgentInfo queryByCorporateIdAgentName(Long corporateId, String platformId, String agentName);



    Long getEarliestAgentId(Long corporateId);

    /**
     * @Param platformId
     * @Param agentType
     * @Return java.util.List<com.semple.manager.base.bean.ocean.AgentInfo>
     * @Author feilong
     * @Date 2026/4/10 16:38
     * @Description 获取平台下的代理商Id列表, 内部刷新token任务调用
     */
    List<Long> queryByPlatformIdAndAgentType(String platformId, Integer agentType);

}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.OneStopAuthInfo;
import com.semple.manager.base.bean.xhs.XhsAppConfigInfo;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className OneStopAuthInfoService
 * @date 2024/7/29
 * @description 一站式授权信息service
 */
@Mapper
public interface OneStopAuthInfoService extends IService<OneStopAuthInfo> {

    /***
     * @author feilong
     * @description //新增授权细信息
     * @date  2024/7/29 上午11:55
     * @param oneStopAuthInfo
     * @return * @return {@link boolean }
     **/
    Long insert(String userId,OneStopAuthInfo oneStopAuthInfo);

    /***
     * @author feilong
     * @description //更新授权人，授权账户，授权类型
     * @date  2024/7/29 上午11:58
     * @param oneStopAuthInfo
     * @return * @return {@link boolean }
     **/
    boolean update(String userId, Long id,OneStopAuthInfo oneStopAuthInfo);

    Boolean updateAuthStatusCode(Long agentId,String authUser, String authTypeCode, String authStatusCode );

    /***
     * @author feilong
     * @description //获取授权链接
     * @date  2024/7/29 上午11:56
     * @param id
     * @return * @return {@link String }
     **/
    String auth(String authUser, Long id);

    /***
     * @author feilong
     * @description //分页获取授权列表
     * @date  2024/7/29 上午11:56
     * @param pageIndex
     * @param pageSize
     * @param accountOwner
     * @return * @return {@link Page< OneStopAuthInfoRespVo> }
     **/
    Page<OneStopAuthInfoRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String accountOwner);

    List<OneStopAuthInfoRespVo> findByAgentIdAndAuthTypeCode(Long agentId, String AuthTypeCode);

    /**
     * 修改授权信息（授权账号、账号所属人）
     * @return
     */
    Boolean updateAuthInfo(OneStopAuthInfo oneStopAuthInfo);

    /**
     * 小红书app账号类型下拉列表
     * @param agentId
     * @return
     */
    List<String> queryXhsAppTypeList(Long agentId);

    /**
     * 根据appId查询小红书secret
     * @param appId
     * @return
     */
    XhsAppConfigInfo querySecretByAppId(String appId);

    /**
     * 更新小红书一站式授权状态码
     * @param appId
     * @param authStatusCode
     * @return
     */
    Boolean changeAuthStatusCode(String appId, String authStatusCode, String acctId, String virtualSellerId);

    /**
     * 获取巨量、千川对应的accesstoken
     * @return
     */
    String getOceanAccessToken(Long agentId, String acctTypeClassName);
}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CustomerGroupInfo;
import com.semple.manager.base.vo.req.AddCustomerGroupInfoReqVo;
import com.semple.manager.base.vo.resp.CustomerGroupInfoRespVo;
import com.semple.manager.base.vo.resp.GetCustGroupInfoRespVo;
import com.semple.manager.out.vo.resp.WechatMsgRespVo;
import com.semple.manager.utils.util.Result;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface CustomerGroupInfo
 * @date 2024/6/28
 * @description TODO
 */
public interface CustomerGroupInfoService extends IService<CustomerGroupInfo> {

    /***
     * @author feilong
     * @description //客户绑定群
     * @date  2024/7/1 下午2:07
     * @param addCustomerGroupInfoReqVo
     * @return * @return {@link boolean }
     **/
    boolean insert(AddCustomerGroupInfoReqVo addCustomerGroupInfoReqVo);

    /**
     * @author feilong
     * @description //更新群名称
     * @date  2024/7/1 下午2:20
     * @param id
     * @param customerGroupInfo
     * @return * @return {@link Result<String> }
     **/
    Result<String> updateGroupName(Long id, CustomerGroupInfo customerGroupInfo);




    Integer updateGroupName(Long id,String wechatUserId);

    /**
     * @author feilong
     * @description //客户换绑群
     * @date  2024/7/1 下午2:07
     * @param id
     * @param customerGroupInfo
     * @return * @return {@link boolean }
     **/
    boolean update(Long id, CustomerGroupInfo customerGroupInfo);

    /**
     * @author feilong
     * @description //客户解绑群
     * @date  2024/7/1 下午2:07
     * @param id
     * @return * @return {@link Boolean }
     **/
    boolean delete(Long id);

    /**
     * @author feilong
     * @description //分页获取全部群信息
     * @date  2024/7/1 下午2:07
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Result<List<CustomerGroupInfoRespVo>> }
     **/
    Page<CustomerGroupInfoRespVo> findAll(Integer pageIndex, Integer pageSize, String custId);




    /***
     * 根据客户id 和消息平台code 查询所属群
     * @author aofaming
     * @date 2024/9/4 18:28
       * @param custId 
 * @param messagePlatformCode 
       * @return List<CustomerGroupInfo> 
     */
    List<CustomerGroupInfo> getCustGroup(String custId,String messagePlatformCode);


    /***
     * 客户与群解绑
     * @param custId
     * @param groupId
     * @return
     */
    int unbind(String custId, String groupId);



    /***
     * 获取群最近50条消息
     * @param custId
     * @return
     */
    Page<WechatMsgRespVo> getMsgRecord(String id, String sendTime, Integer pageIndex, Integer pageSize);



    Boolean revokeMsg(String guid, String ip, String messageId, String conversationId);



    List<GetCustGroupInfoRespVo> getCustGroupInfo(String custId,String messagePlatformCode);
}

package com.semple.manager.payrecord.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.payrecord.bean.CustomerGroupInfo;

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
     * 根据客户id 和消息平台code 查询所属群
     * @author aofaming
     * @date 2024/9/4 18:28
       * @param custId 
 * @param messagePlatformCode 
       * @return List<CustomerGroupInfo> 
     */
    List<CustomerGroupInfo> getCustGroup(String custId,String messagePlatformCode);

}

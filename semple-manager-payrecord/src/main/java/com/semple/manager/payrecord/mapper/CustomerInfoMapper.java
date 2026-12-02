package com.semple.manager.payrecord.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.payrecord.bean.CustomerInfo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;


/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface CustomerInfo
 * @date 2024/6/28
 * @description 客户信息mapper
 */
@Repository
public interface CustomerInfoMapper extends BaseMapper<CustomerInfo> {

    /***
     * 根据收款账户，收款账号，代理商 查询客户
     * @author aofaming
     * @date 2024/8/8 10:15
       * @param paramMap
       * @return List<CustomerInfo>
     */
    List<CustomerInfo> queryCust(Map<String,Object> paramMap);


    /****
     * 查询收款账户绑定客户
     * @param paramMap
     * @return
     */
    List<CustomerInfo> queryBindCust(Map<String,Object> paramMap);



    int queryCountByUserId(Map<String,Object> paramMap);
}

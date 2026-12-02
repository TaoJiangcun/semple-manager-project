package com.semple.manager.payrecord.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.payrecord.bean.AgentInfo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName AgentInfoMapper
 * @Description 代理商信息表 Mapper 接口
 * @Author aofaming
 * @Date 2024/7/8 17:55
 * @Version 1.0
 */
@Repository
public interface AgentInfoMapper extends BaseMapper<AgentInfo> {



    /***
     * 查询收款账户对应的代理商
     * @author aofaming
     * @date 2024/8/7 19:22
       * @param collectAcctName
 * @param collectAcctNo
       * @return List<AgentInfo>
     */
    List<String> queryCollectAcctAgent(@Param("collectAcctName") String collectAcctName,@Param("collectAcctNo") String collectAcctNo);


    /***
     * 查询小红书收款账户对应的代理商
     * @author aofaming
     * @date 2024/8/7 19:22
     * @param collectAcctName
     * @param collectAcctNo
     * @return List<AgentInfo>
     */
    List<String> queryXhsCollectAcctAgent(@Param("collectAcctName") String collectAcctName,@Param("collectAcctNo") String collectAcctNo);
}

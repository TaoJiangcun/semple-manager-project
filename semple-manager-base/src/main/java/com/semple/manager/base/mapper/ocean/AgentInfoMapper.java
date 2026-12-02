package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryAgentInfoRespVo;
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
public interface AgentInfoMapper  extends BaseMapper<AgentInfo> {

    @DataPermission
    IPage<QueryAgentInfoRespVo> findPage(Page<QueryAgentInfoRespVo> page, @Param("corporateId") Long corporateId, @Param("ew") Wrapper<AgentInfo> queryWrapper);

    //@DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryAgentInfoRespVo> findList(@Param("corporateId") Long corporateId, @Param("ew") Wrapper<AgentInfo> queryWrapper);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    QueryAgentInfoRespVo findById(@Param("id") Long id);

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

     /**
       * @author feilong
       * @date 2025/9/18 10:50
      * @param corporateId
      * @param agentType
      * @return Integer
       * @description 根据公司id和代理商类型查询代理商数量
       */
    Integer countByCorporateIdAndAgentType(@Param("corporateId") Long corporateId,@Param("agentType") Integer agentType);

    /**
       * @author feilong
       * @date 2025/9/18 10:50
      * @param corporateId
      * @param agentType
      * @param shortName
      * @return Integer
       * @description 根据公司id、代理商类型和简称查询代理商数量
       */
    Integer countByCorporateIdAndAgentTypeAndShortName(@Param("corporateId") Long corporateId,@Param("agentType") Integer agentType,@Param("shortName") String shortName );

}

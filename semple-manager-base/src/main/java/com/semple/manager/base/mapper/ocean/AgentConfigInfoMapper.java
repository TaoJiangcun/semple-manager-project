package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.AgentConfigInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.base.vo.resp.GetCorporateAgentConfigRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @className AgentConfigInfoMapper
 * @date 2024/7/29
 * @description 代理商配置信息mapper
 */

public interface AgentConfigInfoMapper extends BaseMapper<AgentConfigInfo> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<AgentConfigInfoRespVo> findPage(Page<AgentConfigInfoRespVo> page, @Param(Constants.WRAPPER) Wrapper<AgentConfigInfo> wrapper);

    List<AgentConfigInfoRespVo> findList(@Param(Constants.WRAPPER) Wrapper<AgentConfigInfo> wrapper);



    List<GetCorporateAgentConfigRespVo> getAgentConfigByCorporateId (@Param("corporateIds")List<Long> corporateIds);



    List<GetCorporateAgentConfigRespVo> getAgentConfigByAgentId(@Param("agentId")Long agentId,@Param("acctTypeClassName")String acctTypeClassName);
}
package com.semple.manager.payrecord.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.payrecord.bean.AgentConfigInfo;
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

    List<AgentConfigInfoRespVo> findList(@Param(Constants.WRAPPER) Wrapper<AgentConfigInfo> wrapper);
}
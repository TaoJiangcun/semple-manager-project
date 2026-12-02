package com.semple.manager.report.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.report.bean.AgentInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * @ClassName AgentInfoMapper
 * @Description 代理商信息表 Mapper 接口
 * @Author aofaming
 * @Date 2024/7/8 17:55
 * @Version 1.0
 */
@Mapper
public interface AgentInfoMapper  extends BaseMapper<AgentInfo> {
}

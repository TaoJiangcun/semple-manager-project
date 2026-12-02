package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.hotmaterialderive.annotation.DataPermission;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiser;
import com.semple.manager.hotmaterialderive.resp.vo.QueryAdvAllRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HotMaterialAdvertiserMapper extends BaseMapper<HotMaterialAdvertiser> {



    void batchInsert(List<HotMaterialAdvertiser> list);



    @DataPermission
    List<QueryAdvAllRespVo> queryAll(@Param("agentId") Long agentId);



    void deleteByCorporateId(Long corporateId);



    List<Long>  queryByGroupByAgentId(Long corporateId);
}

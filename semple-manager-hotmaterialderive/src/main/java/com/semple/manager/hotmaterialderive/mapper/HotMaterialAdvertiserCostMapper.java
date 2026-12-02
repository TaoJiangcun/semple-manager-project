package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.hotmaterialderive.annotation.DataPermission;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserCost;
import com.semple.manager.hotmaterialderive.bean.vo.AdvCostDataVo;
import com.semple.manager.hotmaterialderive.req.vo.QueryMaterialReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.QueryAllMaterialRespVo;
import com.semple.manager.hotmaterialderive.resp.vo.QueryMaterialRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HotMaterialAdvertiserCostMapper extends BaseMapper<HotMaterialAdvertiserCost> {



    void batchInsert(@Param("list") List<HotMaterialAdvertiserCost> list,@Param("tableName") String tableName);



    @DataPermission
    Page<QueryMaterialRespVo> queryMaterialByCost(Page page,@Param("queryMaterialReqVo") QueryMaterialReqVo reqVo,@Param("tableName") String tableName);



    List<QueryAllMaterialRespVo>  queryAllVideo(@Param("agentId") Long agentId,@Param("advertiserId") String advertiserId,@Param("corporateId") Long corporateId,@Param("tableName") String tableName);




    AdvCostDataVo queryById(@Param("id") Long id,@Param("tableName") String tableName);


    void deleteByAdvIds(@Param("list") List<String> list,@Param("tableName") String tableName);



    void deleteAdvMaterial(@Param("advertiserId") String advertiserId,@Param("materialId") String materialId,@Param("tableName") String tableName);



    List<Long> queryAdvMaterials(@Param("advertiserId") String advertiserId,@Param("tableName") String tableName);




    void batchUpdate(@Param("list") List<HotMaterialAdvertiserCost> list,@Param("tableName") String tableName);



    void batchUpdateCost(@Param("list") List<HotMaterialAdvertiserCost> list,@Param("tableName") String tableName);


    List<HotMaterialAdvertiserCost> selectByMaterialId(@Param("materialId") String materialId,@Param("tableName") String tableName);
}

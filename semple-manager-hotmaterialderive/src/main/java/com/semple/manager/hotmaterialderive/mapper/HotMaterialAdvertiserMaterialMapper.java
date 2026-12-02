package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserMaterial;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HotMaterialAdvertiserMaterialMapper extends BaseMapper<HotMaterialAdvertiserMaterial> {


    void batchInsert(List<HotMaterialAdvertiserMaterial> list);



    void deleteByAdvIds(List<String> advertiserId);



    void deleteAdvMaterial(String advertiserId,String materialId);
}

package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.hotmaterialderive.bean.HotMaterialDeriveTaskVideo;
import com.semple.manager.hotmaterialderive.resp.vo.TaskVideoRespVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


@Mapper
public interface HotMaterialDeriveTaskVideoMapper extends BaseMapper<HotMaterialDeriveTaskVideo> {


    List<TaskVideoRespVo> queryList(String id);



    void batchInsert(List<HotMaterialDeriveTaskVideo> list);
}

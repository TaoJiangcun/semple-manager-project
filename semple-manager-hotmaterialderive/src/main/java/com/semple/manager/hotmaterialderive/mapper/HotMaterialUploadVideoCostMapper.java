package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.hotmaterialderive.bean.HotMaterialUploadVideoCost;
import com.semple.manager.hotmaterialderive.resp.vo.UploadVideoCostRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HotMaterialUploadVideoCostMapper extends BaseMapper<HotMaterialUploadVideoCost> {


    void batchInsert(List<HotMaterialUploadVideoCost> list);



    void batchUpdate(List<HotMaterialUploadVideoCost> list);

    List<String> findGroupByAdvertiserId(@Param("corporateId") Long corporateId,@Param("acctType") String acctType);


    List<Long> queryAdvMaterials(String advertiserId);



    Page<UploadVideoCostRespVo>  queryList(Page page,@Param("corporateId") Long corporateId);
}

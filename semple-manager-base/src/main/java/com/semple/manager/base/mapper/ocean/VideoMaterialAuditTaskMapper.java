package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.VideoMaterialAuditTask;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.MaterialAuditTaskRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VideoMaterialAuditTaskMapper extends BaseMapper<VideoMaterialAuditTask> {



    Page<MaterialAuditTaskRespVo> queryAuditTaskList(Page page,@Param("videoId") Long videoId,@Param("corporateId") Long corporateId);

    List<MaterialAuditTaskRespVo> getAuditTaskList(@Param("videoId") String videoId);




    List<VideoMaterialAuditTask> batchUpdate(@Param("list") List<VideoMaterialAuditTask> list);
}

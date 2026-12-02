package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.hotmaterialderive.bean.HotMaterialDeriveTask;
import com.semple.manager.hotmaterialderive.req.vo.QueryTaskReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.TaskListRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface HotMaterialDeriveTaskMapper extends BaseMapper<HotMaterialDeriveTask> {




    Page<TaskListRespVo>  findPage(Page page,@Param("queryTaskReqVo") QueryTaskReqVo reqVo);



    int getSuccessCount(Long corporateId);


    int getFailCount(Long corporateId);
}

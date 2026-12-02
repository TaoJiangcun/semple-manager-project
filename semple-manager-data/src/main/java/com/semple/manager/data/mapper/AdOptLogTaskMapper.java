package com.semple.manager.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.vo.req.QueryTaskListReqVo;
import com.semple.manager.data.vo.resp.QueryTaskListRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * @ClassName I
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 15:00
 * @Version 1.0
 */
@Repository
public interface AdOptLogTaskMapper extends BaseMapper<AdOptLogTask> {


    Page<QueryTaskListRespVo> queryList(Page<QueryTaskListReqVo> page,@Param("queryTaskListReqVo") QueryTaskListReqVo reqVo);
}

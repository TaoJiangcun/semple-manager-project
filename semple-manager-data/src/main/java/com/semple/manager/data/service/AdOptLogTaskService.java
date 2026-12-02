package com.semple.manager.data.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.vo.req.AddTaskReqVo;
import com.semple.manager.data.vo.req.QueryTaskListReqVo;
import com.semple.manager.data.vo.resp.QueryTaskListRespVo;

/**
 * @ClassName AdOptLogTaskService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 15:02
 * @Version 1.0
 */
public interface AdOptLogTaskService {



    /***
     * 添加生成操作日志任务
     * @author aofaming
     * @date 2024/11/1 15:18
       * @param addTaskReqVo 
       
     */
    Long addTask(AddTaskReqVo addTaskReqVo);


    void updateTask(AdOptLogTask task);


    Page<QueryTaskListRespVo>  queryList(QueryTaskListReqVo reqVo);


    void retry(Long id);
}

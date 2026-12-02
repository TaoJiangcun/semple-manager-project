package com.semple.manager.data.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.AdOptLogMonitorTask;
import com.semple.manager.data.vo.req.AddMonitorTaskReqVo;
import com.semple.manager.data.vo.req.QueryMonitorTaskListReqVo;
import com.semple.manager.data.vo.resp.QueryMonitorTaskListRespVo;
import org.springframework.web.multipart.MultipartFile;

/**
 * @ClassName AdOptLogTaskService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 15:02
 * @Version 1.0
 */
public interface AdOptLogMonitorTaskService {



    /***
     * 添加生成操作日志任务
     * @author aofaming
     * @date 2024/11/1 15:18
       * @param addTaskReqVo 
       
     */
    Long addTask(AddMonitorTaskReqVo addTaskReqVo);


    /***
     * 更新任务
     * @param adOptLogMonitorTask
     */
    void updateTask(AdOptLogMonitorTask adOptLogMonitorTask);


    /***
     * 查询任务列表
     * @param reqVo
     * @return
     */
    Page<QueryMonitorTaskListRespVo>  queryList(QueryMonitorTaskListReqVo reqVo);


    /***
     * 任务失败重试
     * @param id
     */
    void retry(Long id);


    /***
     * 导入广告账户
     * @param multipartFile
     * @return
     */
    String uploadImportExcel(MultipartFile file);



    /***
     * 导入广告账户excel到服务器
     * @param fileName
     */
    void uploadImportExcel(String fileName,String agentType,String platform);
}

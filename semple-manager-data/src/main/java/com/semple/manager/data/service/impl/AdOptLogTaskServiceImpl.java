package com.semple.manager.data.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.mapper.AdOptLogTaskMapper;
import com.semple.manager.data.service.AdOptLogTaskService;
import com.semple.manager.data.service.OceanAdJobService;
import com.semple.manager.data.service.OceanBendituiJobService;
import com.semple.manager.data.service.OceanBendituiToolService;
import com.semple.manager.data.service.OceanQianchuanJobService;
import com.semple.manager.data.service.XhsJgJobService;
import com.semple.manager.data.service.XhsJgToolService;
import com.semple.manager.data.vo.req.AddTaskReqVo;
import com.semple.manager.data.vo.req.QueryTaskListReqVo;
import com.semple.manager.data.vo.resp.QueryTaskListRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @ClassName AdOptLogTaskServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 15:03
 * @Version 1.0
 */
@Service
public class AdOptLogTaskServiceImpl implements AdOptLogTaskService {



    @Autowired
    private AdOptLogTaskMapper adOptLogTaskMapper;


    @Autowired
    private OceanQianchuanJobService oceanQianchuanJobService;


    @Autowired
    private OceanAdJobService oceanAdJobService;

    @Autowired
    private XhsJgJobService xhsJgJobService;


    @Autowired
    private OceanBendituiJobService oceanBendituiJobService;




    @Override
    public Long addTask(AddTaskReqVo addTaskReqVo) {
        AdOptLogTask adOptLogTask = new AdOptLogTask();
        adOptLogTask.setAccts(addTaskReqVo.getAccts());
        adOptLogTask.setStartTime(addTaskReqVo.getStartTime());
        adOptLogTask.setEndTime(addTaskReqVo.getEndTime());
        adOptLogTask.setTaskStatus(1);
        adOptLogTask.setAcctType(addTaskReqVo.getAcctType());
        adOptLogTask.setAgentType(addTaskReqVo.getAgentType());
        adOptLogTask.setRemark(addTaskReqVo.getRemark());
        adOptLogTaskMapper.insert(adOptLogTask);
        return adOptLogTask.getId();
    }

    @Override
    public void updateTask(AdOptLogTask task) {
        adOptLogTaskMapper.updateById(task);
    }

    @Override
    public Page<QueryTaskListRespVo> queryList(QueryTaskListReqVo reqVo) {
        Page<QueryTaskListReqVo> page = new Page<>(reqVo.getPageIndex(),reqVo.getPageSize());
        return adOptLogTaskMapper.queryList(page,reqVo);
    }

    @Override
    public void retry(Long id) {
        AdOptLogTask adOptLogTask =adOptLogTaskMapper.selectById(id);
        if(adOptLogTask!=null){
            if(adOptLogTask.getAcctType().equals("qianchuan")&&adOptLogTask.getAccts().equals("固定账户")){
                oceanQianchuanJobService.generateAdLog(adOptLogTask.getAgentType(),adOptLogTask.getId(), DataConstants.GENERATE_TYPE_AUTO,null,adOptLogTask.getStartTime(),adOptLogTask.getEndTime());
            }else if (adOptLogTask.getAcctType().equals("ad")&&adOptLogTask.getAccts().equals("固定账户")){
                oceanAdJobService.generateAdLog(adOptLogTask.getAgentType(),adOptLogTask.getId(),DataConstants.GENERATE_TYPE_AUTO,null,adOptLogTask.getStartTime(),adOptLogTask.getEndTime());
            }else if (adOptLogTask.getAcctType().equals("jg")&&adOptLogTask.getAccts().equals("固定账户")){
                xhsJgJobService.generateAdLog(adOptLogTask.getAgentType(),adOptLogTask.getId(),DataConstants.GENERATE_TYPE_AUTO,null,adOptLogTask.getStartTime(),adOptLogTask.getEndTime());
            }else if(adOptLogTask.getAcctType().equals("benditui")&&adOptLogTask.getAccts().equals("固定账户")){
                oceanBendituiJobService.generateAdLog(adOptLogTask.getAgentType(),adOptLogTask.getId(),DataConstants.GENERATE_TYPE_AUTO,null,adOptLogTask.getStartTime(),adOptLogTask.getEndTime());
            }else if(adOptLogTask.getAcctType().equals("qianchuan")&&!adOptLogTask.getAccts().equals("固定账户")){
                List<String> list = new ArrayList<>(Arrays.asList(adOptLogTask.getAccts().split(",")));
                AdOptLogTask  task = new AdOptLogTask();
                task.setId(id);
                task.setTaskStatus(1);
                task.setUpdateTime(new Date());
                updateTask(task);
                oceanQianchuanJobService.generateAdLog(adOptLogTask.getAgentType(), adOptLogTask.getId(), DataConstants.GENERATE_TYPE_MANUAL, list, adOptLogTask.getStartTime(), adOptLogTask.getEndTime());
            }else if (adOptLogTask.getAcctType().equals("ad")&&!adOptLogTask.getAccts().equals("固定账户")){
                List<String> list = new ArrayList<>(Arrays.asList(adOptLogTask.getAccts().split(",")));
                AdOptLogTask  task = new AdOptLogTask();
                task.setId(id);
                task.setTaskStatus(1);
                task.setUpdateTime(new Date());
                updateTask(task);
                oceanAdJobService.generateAdLog(adOptLogTask.getAgentType(),adOptLogTask.getId(),DataConstants.GENERATE_TYPE_MANUAL,list,adOptLogTask.getStartTime(),adOptLogTask.getEndTime());
            }else if (adOptLogTask.getAcctType().equals("jg")&&!adOptLogTask.getAccts().equals("固定账户")){
                List<String> list = new ArrayList<>(Arrays.asList(adOptLogTask.getAccts().split(",")));
                AdOptLogTask  task = new AdOptLogTask();
                task.setId(id);
                task.setTaskStatus(1);
                task.setUpdateTime(new Date());
                updateTask(task);
                xhsJgJobService.generateAdLog(adOptLogTask.getAgentType(), adOptLogTask.getId(), DataConstants.GENERATE_TYPE_MANUAL, list, adOptLogTask.getStartTime(), adOptLogTask.getEndTime());
            }else if (adOptLogTask.getAcctType().equals("benditui")&&!adOptLogTask.getAccts().equals("固定账户")){
                List<String> list = new ArrayList<>(Arrays.asList(adOptLogTask.getAccts().split(",")));
                AdOptLogTask  task = new AdOptLogTask();
                task.setId(id);
                task.setTaskStatus(1);
                task.setUpdateTime(new Date());
                updateTask(task);
                oceanBendituiJobService.generateAdLog(adOptLogTask.getAgentType(), adOptLogTask.getId(), DataConstants.GENERATE_TYPE_MANUAL, list, adOptLogTask.getStartTime(), adOptLogTask.getEndTime());
            }
        }
    }
}

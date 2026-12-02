package com.semple.manager.hotmaterialderive.service;

import com.semple.manager.hotmaterialderive.req.vo.QueryTaskReqVo;
import com.semple.manager.hotmaterialderive.req.vo.SubmitDeriveTaskReqVo;
import com.semple.manager.hotmaterialderive.req.vo.TaskStatusMsgReqVo;
import com.semple.manager.hotmaterialderive.req.vo.UploadMaterialReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.DeriveTaskRespVo;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

public interface HotMaterialDeriveTaskService {


    /***
     * 查询任务列表及统计信息
     * @param reqVo
     * @return
     */
    DeriveTaskRespVo findPage(QueryTaskReqVo reqVo, Long corporateId);




    int delete(List<Long> ids);




    void submitDeriveTask(SubmitDeriveTaskReqVo reqVo,Long corporateId);



    void taskStatusMsg(JSONObject jsonObject, String messageId);




    void batchUpload(List<UploadMaterialReqVo> list);
    void upload(UploadMaterialReqVo reqVo);
}

package com.semple.manager.hotmaterialderive.resp.vo;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

@Data
public class DeriveTaskRespVo implements java.io.Serializable{


    //成功数量
    private Integer successCount;

    //失败数量
    private Integer failCount;

    //裂变任务分页结果
    private Page<TaskListRespVo> page;
}

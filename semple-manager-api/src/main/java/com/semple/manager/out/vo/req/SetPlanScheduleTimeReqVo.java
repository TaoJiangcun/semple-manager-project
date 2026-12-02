package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryPlanScheduleTimeReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/4/10 15:10
 * @Version 1.0
 */

@Data
public class SetPlanScheduleTimeReqVo implements Serializable {

    private String scheduleTime;


    private List<ScheduleTimeListReqVo> list;

}

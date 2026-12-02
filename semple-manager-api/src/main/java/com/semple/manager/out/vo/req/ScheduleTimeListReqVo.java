package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ScheduleTimeListReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/4/10 15:14
 * @Version 1.0
 */

@Data
public class ScheduleTimeListReqVo implements Serializable {

    private Long forenoon;

    private Long afternoon;
}

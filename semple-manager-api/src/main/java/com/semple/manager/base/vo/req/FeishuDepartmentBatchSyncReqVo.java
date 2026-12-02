package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 飞书部门批量同步请求。
 */
@Data
public class FeishuDepartmentBatchSyncReqVo implements Serializable {

    private Long corporateId;

    private List<DepartmentItem> departments = new ArrayList<>();

    /**
     * 飞书部门数据，父部门和负责人均使用飞书开放平台ID传递。
     */
    @Data
    public static class DepartmentItem implements Serializable {
        private String openDepartmentId;
        private String departmentName;
        private String parentOpenDepartmentId;
        private String leaderOpenUserId;
        private Integer orderNum;
        private Boolean deleted;
    }
}

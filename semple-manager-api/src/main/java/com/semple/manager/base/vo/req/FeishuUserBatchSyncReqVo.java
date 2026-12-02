package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 飞书用户批量同步请求。
 */
@Data
public class FeishuUserBatchSyncReqVo implements Serializable {

    private Long corporateId;

    private List<UserItem> users = new ArrayList<>();

    /**
     * 用户仅使用open_id关联，不处理飞书user_id。
     */
    @Data
    public static class UserItem implements Serializable {
        private String openUserId;
        private String userName;
        private String email;
        private String mobile;
        private String gender;
        private String avatar;
        private String primaryOpenDepartmentId;
        private String status;
        private Boolean deleted;
    }
}

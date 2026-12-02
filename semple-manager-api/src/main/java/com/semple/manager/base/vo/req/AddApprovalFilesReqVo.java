package com.semple.manager.base.vo.req;

import lombok.Data;

/**
 * @author longfei
 * @classname AddApprovalFiles
 * @date 2024-10-14 14:02
 * @description   审批文件上传
 */
@Data
public class AddApprovalFilesReqVo {
    private String[] fileCodes;
    private String[] fileUrls;
}

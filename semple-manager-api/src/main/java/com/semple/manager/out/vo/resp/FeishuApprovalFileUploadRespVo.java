package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.out.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className FeishuApprovalFileUploadRespVo
 * @date 2024/8/7
 * @description TODO
 */
@Data
public class FeishuApprovalFileUploadRespVo implements Serializable {
    private String code;
    private String url;
}

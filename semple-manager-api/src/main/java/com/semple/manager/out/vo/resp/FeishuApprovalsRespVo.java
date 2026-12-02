package com.semple.manager.out.vo.resp;

import lombok.Data;
import org.json.JSONArray;

import java.io.Serializable;
import java.util.List;

/**
 * packageName com.semple.manager.out.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className FeishuApprovalsRespVo
 * @date 2024/8/2
 * @description 飞书审批定义获取响应
 */

@Data
public class FeishuApprovalsRespVo implements Serializable {
    // 审批名称
    private String approvalName;
    // 审批定义状态 ACTIVE：已启 INACTIVE：已停用 DELETED：已删除 UNKNOWN：未知
    private String status;
    // 审批控件信息
    private String form;
    // 审批节点信息
    private JSONArray nodeList;
    //审批可见人列表
    private JSONArray viewers;
}

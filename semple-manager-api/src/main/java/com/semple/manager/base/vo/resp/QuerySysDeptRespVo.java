package com.semple.manager.base.vo.resp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QuerySysDeptRespVo
 * @date 2024/7/12
 * @description 部门信息返回
 */
@Data
public class QuerySysDeptRespVo implements Serializable {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    // 部门名称
    private String deptName;

    // 父部门id
    private String parentDeptId;

    //部门负责人
    private String  leaderUserId;

    //关联公司id
    private Long corporateId;

    //显示顺序
    private Integer order;
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
    private String updateBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date updateTime;
}

package com.semple.manager.hotmaterialderive.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className DepartmentInfo
 * @date 2024/7/9
 * @description 部门信息实体类
 */
@Data
public class SysDept extends BaseEntity implements Serializable {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    private String openDeptId;

    // 部门名称
    private String deptName;

    // 父部门id
    private String parentDeptId;

    //部门负责人
    private String  leaderUserId;

    //关联公司id
    private Long corporateId;

    //显示顺序
    private Integer orderNum;

}

package com.semple.manager.hotmaterialderive.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className UserInfo
 * @date 2024/7/9
 * @description 用户信息实体类
 */
@Data
public class SysUser extends BaseEntity implements Serializable {
    //用户id
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String openUserId;
    // 用户名
    private String userName;
    // 邮箱
    private String email;
    // 手机号
    private String mobile;
    // 性别 0 保密 1 男 2女  3其他
    private String gender;
    //头像
    private String avatar;
    // 公司id
    private Long corporateId;
    // 部门id
    private String deptId;
    // 用户状态
    private String status;
    @Version
    private Integer version;
}

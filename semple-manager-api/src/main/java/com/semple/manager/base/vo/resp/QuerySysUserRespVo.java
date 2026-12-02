package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.DataMasking;
import com.semple.manager.utils.enums.DataMaskingType;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QuerySysUserRespVo
 * @date 2024/7/12
 * @description 返回用户信息类
 */
@Data
public class QuerySysUserRespVo implements Serializable {
    //用户id
    private String id;
    // 用户名
    private String userName;
    // 邮箱
    @DataMasking(DataMaskingType.EMAIL)
    private String email;
    // 手机号
    @DataMasking(DataMaskingType.PHONE)
    private String mobile;
    // 性别 0 保密 1 男 2女  3其他
    private String genderCode;
    private String genderName;
    //头像
    private String avatar;
    // 公司id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;
    // 公司名称
    private String corporateName;
    // 部门id
    private String deptId;
    // 部门id
    private String deptName;
    // 用户状态
    private String statusCode;
    private String statusName;
    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
    private String updatedBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date updatedTime;
}

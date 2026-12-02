package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName AddRoleMenuDataSReqvo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/5 15:17
 * @Version 1.0
 */
@Data
public class AddRoleMenuDataSReqVo implements Serializable {



    //角色id
    @NotNull(message = "角色id不能为空")
    private Long roleId;



    private List<RoleMenuDataSReqVo> actions;
}

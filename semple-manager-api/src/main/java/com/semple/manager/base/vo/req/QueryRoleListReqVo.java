package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * @ClassName QueryRoleListReqVo
 * @Description 查询角色列表请求vo
 * @Author aofaming
 * @Date 2024/7/15 16:48
 * @Version 1.0
 */
@Data
public class QueryRoleListReqVo implements Serializable {


    //公司id
    private Long corporateId;

    //角色id
    private Long roleId;

    //用户名称
    private String userName;

    @NotNull(message = "pageNum当前页不能为空")
    @Min(value = 1, message = "pageNum当前页不能小于1")
    private int pageIndex;

    @NotNull(message = "pageSize每页的数量不能为空")
    private int pageSize;


}

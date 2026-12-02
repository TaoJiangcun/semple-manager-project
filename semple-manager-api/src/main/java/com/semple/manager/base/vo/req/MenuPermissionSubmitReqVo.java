package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/3/4 9:20
 * @description:
 */
@Data
public class MenuPermissionSubmitReqVo {

    @NotNull(message = "角色id不能为空")
    private Long roleId;

    @NotNull(message = "顶层ID不能为空")
    private Long rootId;

    /**
     * 操作人
     */
    private String userId;

    /**
     * 菜单权限
     */
    private List<MenuPermissionScope> scopeList;

    /**
     * 数据权限
     */
    private List<DataScope> dataScopeList;

    /**
     * 菜单权限
     */
    @Data
    public static class MenuPermissionScope{

        /**
         * 主菜单id
         */
        private Long menuId;

        /**
         * 子菜单id
         */
        private List<Long> childMenuIds;
    }


    /**
     * 数据权限
     */
    @Data
    public static class DataScope {
        /**
         * 菜单id
         */
        private Long menuId;

        /**
         * 数据权限选中的value
         */
        private Integer selectPermission;
    }

}

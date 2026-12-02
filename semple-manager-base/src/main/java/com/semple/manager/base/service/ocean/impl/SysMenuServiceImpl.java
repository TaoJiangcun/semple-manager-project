package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.semple.manager.base.bean.ocean.SysDictItem;
import com.semple.manager.base.bean.ocean.SysRoleMenu;
import com.semple.manager.base.bean.ocean.SysRoleMenuDataScope;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.system.SysMenu;
import com.semple.manager.base.bean.system.SysRole;
import com.semple.manager.base.bean.vo.RoleMenuVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.SysMenuService;
import com.semple.manager.base.service.ocean.SysRoleService;
import com.semple.manager.base.service.ocean.SysUserService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.node.ForestNodeMerger;
import com.semple.manager.node.INode;
import com.semple.manager.utils.util.JsonUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @ClassName SysMenuServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/12 11:56
 * @Version 1.0
 */
@Service
@Slf4j
public class SysMenuServiceImpl implements SysMenuService {


    @Autowired
    private SysMenuMapper sysMenuMapper;


    @Autowired
    private SysDictItemMapper sysDictItemMapper;


    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;


    @Autowired
    private SysRoleMapper sysRoleMapper;


    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysUserService sysUserService;


    @Autowired
    private SysRoleMenuDataScopeMapper sysRoleMenuDataScopeMapper;


    @Autowired(required = false)
    private HttpServletRequest request;

    @Override
    public List<GetMenusRespVo> getMenus(Long rootId) {
        return getAllMenu(rootId, null);
    }

    @Override
    public List<GetMenusRespVo> getDataScopeMenus(Long rootId) {
        List<String> dictTypeCodes = Arrays.asList("DATA_SCOPE_SELECT_DESPONS,DATA_SCOPE_SELECT_CREATEBY,DATA_SCOPE_SELECT_ALL,DATA_SCOPE_SELECT_HEAD,DATA_SCOPE_SELECT_DESP_BUSIN".split(","));
        List<SysDictItem> dictItemList = sysDictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .in(SysDictItem::getDictTypeCode, dictTypeCodes));
        if (CollectionUtil.isEmpty(dictItemList)) {
            return Collections.EMPTY_LIST;
        }
        Map<String, List<SysDictItemRespVo>> sysDictMap = BeanUtil.copyToList(dictItemList, SysDictItemRespVo.class).stream().collect(Collectors.groupingBy(SysDictItemRespVo::getDictTypeCode));


        List<SysDictItemRespVo> dataScopeSelectDespopns = sysDictMap.containsKey("DATA_SCOPE_SELECT_DESPONS") ? sysDictMap.get("DATA_SCOPE_SELECT_DESPONS") : Collections.EMPTY_LIST;
        List<SysDictItemRespVo> dataScopeSelectCreateBy = sysDictMap.containsKey("DATA_SCOPE_SELECT_CREATEBY") ? sysDictMap.get("DATA_SCOPE_SELECT_CREATEBY") : Collections.EMPTY_LIST;
        List<SysDictItemRespVo> dataScopeSelectAll = sysDictMap.containsKey("DATA_SCOPE_SELECT_ALL") ? sysDictMap.get("DATA_SCOPE_SELECT_ALL") : Collections.EMPTY_LIST;
        List<SysDictItemRespVo> dataScopeSelectHead = sysDictMap.containsKey("DATA_SCOPE_SELECT_HEAD") ? sysDictMap.get("DATA_SCOPE_SELECT_HEAD") : Collections.EMPTY_LIST;
        List<SysDictItemRespVo> dataScopeSelectResponsBusines = sysDictMap.containsKey("DATA_SCOPE_SELECT_DESP_BUSIN") ? sysDictMap.get("DATA_SCOPE_SELECT_DESP_BUSIN") : Collections.EMPTY_LIST;

        List<Map<String, String>> dataScopeDesponsList = new ArrayList<>();
        for (SysDictItemRespVo item : dataScopeSelectDespopns) {
            Map<String, String> dataScopeMap = new HashMap<>();
            dataScopeMap.put("label", item.getDictItemName());
            dataScopeMap.put("value", item.getDictItemValue());
            dataScopeDesponsList.add(dataScopeMap);
        }

        List<Map<String, String>> dataScopeCreateByList = new ArrayList<>();
        for (SysDictItemRespVo item : dataScopeSelectCreateBy) {
            Map<String, String> dataScopeMap = new HashMap<>();
            dataScopeMap.put("label", item.getDictItemName());
            dataScopeMap.put("value", item.getDictItemValue());
            dataScopeCreateByList.add(dataScopeMap);
        }

        List<Map<String, String>> dataScopeAllList = new ArrayList<>();
        for (SysDictItemRespVo item : dataScopeSelectAll) {
            Map<String, String> dataScopeMap = new HashMap<>();
            dataScopeMap.put("label", item.getDictItemName());
            dataScopeMap.put("value", item.getDictItemValue());
            dataScopeAllList.add(dataScopeMap);
        }

        List<Map<String, String>> dataScopeHeadList = new ArrayList<>();
        for (SysDictItemRespVo item : dataScopeSelectHead) {
            Map<String, String> dataScopeMap = new HashMap<>();
            dataScopeMap.put("label", item.getDictItemName());
            dataScopeMap.put("value", item.getDictItemValue());
            dataScopeHeadList.add(dataScopeMap);
        }

        List<Map<String, String>> dataScopeResponsBusinessList = new ArrayList<>();
        for (SysDictItemRespVo item : dataScopeSelectResponsBusines) {
            Map<String, String> dataScopeMap = new HashMap<>();
            dataScopeMap.put("label", item.getDictItemName());
            dataScopeMap.put("value", item.getDictItemValue());
            dataScopeResponsBusinessList.add(dataScopeMap);
        }

        List<MenuTreeRespVo> menusTreeList = this.getMenuTree(rootId, null);

        return getAllDataScopeMenu(menusTreeList, dataScopeDesponsList, dataScopeCreateByList, dataScopeAllList, dataScopeHeadList, dataScopeResponsBusinessList);
    }

    @Override
    public GetRoleMenusRespVo getRoleMenu(Long roleId, Long rootId) {
        SysRole sysRole = sysRoleMapper.queryById(roleId);
        if (sysRole == null) {
            throw new BaseServiceException(ExceptionEnum.ROLE_NOTEXISTIS_ERROR);
        }
        GetRoleMenusRespVo getRoleMenusRespVo = new GetRoleMenusRespVo();
        getRoleMenusRespVo.setTitle(sysRole.getRoleName());
        getRoleMenusRespVo.setRoleId(roleId);
        if (!StringUtils.isEmpty(sysRole.getRoleKey()) && sysRole.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)) {
            //getRoleMenusRespVo.setMenusList(getAdminRoleMenuTree(rootId));
            getRoleMenusRespVo.setMenusList(getRoleMenuTree(null, rootId));
        } else {
            getRoleMenusRespVo.setMenusList(getRoleMenuTree(roleId, rootId));
        }
        return getRoleMenusRespVo;
    }

    @Override
    public GetRoleDataScopeMenuRespVo getRoleDataScopeMenus(Long roleId, Long parentId) {
        SysRole sysRole = sysRoleMapper.queryById(roleId);
        if (sysRole == null) {
            throw new BaseServiceException(ExceptionEnum.ROLE_NOTEXISTIS_ERROR);
        }
        GetRoleDataScopeMenuRespVo getRoleDataScopeMenuRespVo = new GetRoleDataScopeMenuRespVo();
        getRoleDataScopeMenuRespVo.setTitle(sysRole.getRoleName());
        getRoleDataScopeMenuRespVo.setRoleId(roleId);
        if (!StringUtils.isEmpty(sysRole.getRoleKey()) && sysRole.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)) {
            //getRoleDataScopeMenuRespVo.setMenusList(getAdminRoleDataSMenuTree(parentId));
            getRoleDataScopeMenuRespVo.setMenusList(getRoleDataSMenuTree(null, parentId));
        } else {
            getRoleDataScopeMenuRespVo.setMenusList(getRoleDataSMenuTree(roleId, parentId));
        }
        return getRoleDataScopeMenuRespVo;
    }

    public List<GetMenusRespVo> getAllDataScopeMenu(List<MenuTreeRespVo> menusTreeList, List<Map<String, String>> dataScopeDesponsList,
                                                    List<Map<String, String>> dataScopeCreateByList, List<Map<String, String>> dataScopeAllList
            , List<Map<String, String>> dataScopeHeadList, List<Map<String, String>> dataScopeResponsBusinessList) {

        if (CollectionUtil.isEmpty(menusTreeList)) {
            return Collections.EMPTY_LIST;
        }
        List<GetMenusRespVo> getMenusList = new ArrayList<>();

        for (MenuTreeRespVo menuTree : menusTreeList) {
            GetMenusRespVo getMenusRespVo = new GetMenusRespVo();
            String pathKey = menuTree.getPathKey();
            String menuName = menuTree.getMenuName();
            String menuType = menuTree.getMenuType();
            Long menuId = menuTree.getMenuId();
            String dataSelection = menuTree.getDataSelection();
            //如果是菜单
            if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("respons")) {
                getMenusRespVo.setDataSelectArr(dataScopeDesponsList);
            } else if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("createby")) {
                getMenusRespVo.setDataSelectArr(dataScopeCreateByList);
            } else if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("all")) {
                getMenusRespVo.setDataSelectArr(dataScopeAllList);
            } else if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("head")) {
                getMenusRespVo.setDataSelectArr(dataScopeHeadList);
            } else if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("respons_business")) {
                getMenusRespVo.setDataSelectArr(dataScopeResponsBusinessList);
            }
            getMenusRespVo.setValue(pathKey);
            getMenusRespVo.setLabel(menuName);
            getMenusRespVo.setMenuType(menuType);
            List<GetMenusRespVo> childrenMenus = getAllDataScopeMenu(menuTree.getChildren(), dataScopeDesponsList, dataScopeCreateByList, dataScopeAllList, dataScopeHeadList, dataScopeResponsBusinessList);
            getMenusRespVo.setChildren(childrenMenus);
            getMenusList.add(getMenusRespVo);
        }
        return getMenusList;
    }

    /**
     * 取菜单id下的所有菜单树
     * @param parentId
     * @return
     */
    public List<GetMenusRespVo> getAllMenu(Long parentId, Long roleId) {
//        List<SysMenu> menus = sysMenuMapper.getMenus(parentId);
//        List<GetMenusRespVo> getMenusList = new ArrayList<>();
//        for (SysMenu sysMenu : menus) {
//            GetMenusRespVo getMenusRespVo = new GetMenusRespVo();
//            String pathKey = sysMenu.getPathKey();
//            String menuName = sysMenu.getMenuName();
//            String menuType = sysMenu.getMenuType();
//            Long menuId = sysMenu.getMenuId();
//            //如果是菜单
//
//            getMenusRespVo.setValue(pathKey);
//            getMenusRespVo.setLabel(menuName);
//            getMenusRespVo.setMenuType(menuType);
//            List<GetMenusRespVo> childrenMenus = getAllMenu(menuId);
//            getMenusRespVo.setChildren(childrenMenus);
//            getMenusList.add(getMenusRespVo);
//        }

        List<MenuTreeRespVo> menuTree = this.getMenuTree(parentId, roleId);
        if (CollectionUtil.isEmpty(menuTree)) {
            return Collections.EMPTY_LIST;
        }

        List<MenuTreeRespVo> respVoList = ForestNodeMerger.treeToList(menuTree, MenuTreeRespVo.class);
        respVoList.sort(Comparator.comparing(MenuTreeRespVo::getOrderNum));

        List<GetMenusRespVo> getMenusList = new ArrayList<>();
        GetMenusRespVo menusRespVo = null;
        for (MenuTreeRespVo sysMenu : respVoList) {
            menusRespVo = new GetMenusRespVo();
            menusRespVo.setId(sysMenu.getMenuId());
            menusRespVo.setParentId(sysMenu.getParentId());
            menusRespVo.setValue(sysMenu.getPathKey());
            menusRespVo.setLabel(sysMenu.getMenuName());
            menusRespVo.setMenuType(sysMenu.getMenuType());
            getMenusList.add(menusRespVo);
        }

        return ForestNodeMerger.merge(getMenusList);
    }


    @Override
    public List<MenuTreeRespVo> getMenuTree(Long parentId, Long roleId) {
        List<Long> menuIds = null;
        if (roleId != null) {
            List<SysRoleMenu> sysRoleMenus = sysRoleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>().select(SysRoleMenu::getMenuId).eq(SysRoleMenu::getRoleId, roleId));
            menuIds = sysRoleMenus.stream().map(SysRoleMenu::getMenuId).distinct().collect(Collectors.toList());
            if (CollectionUtil.isEmpty(menuIds)) {
                return Collections.EMPTY_LIST;
            }
        }

        List<SysMenu> menuList = sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .ne(SysMenu::getMenuId, BaseConstant.MENU_ROOT_ID)
                .in(menuIds != null, SysMenu::getMenuId, menuIds));
        if (CollectionUtil.isEmpty(menuList)) {
            return Collections.EMPTY_LIST;
        }

        menuList.forEach(x -> {
            if (x.getOrderNum() == null) {
                x.setOrderNum(Integer.MAX_VALUE);
            }
        });

        List<MenuTreeRespVo> menusTreeRespList = BeanUtil.copyToList(menuList, MenuTreeRespVo.class);
        menusTreeRespList.forEach(x -> x.setId(x.getMenuId()));

        menusTreeRespList.sort(Comparator.comparing(MenuTreeRespVo::getOrderNum));

        List<MenuTreeRespVo> tree = ForestNodeMerger.merge(menusTreeRespList);

        return findChildrenByIdRecursive(tree, parentId);
    }

    /**
     * 使用递归方式遍历菜单树，查找指定ID的节点并返回其子节点
     * @param tree 菜单树
     * @param targetId 目标节点ID
     * @return 目标节点的子节点列表，如果未找到则返回空列表
     */
    public <T extends INode> List<T> findChildrenByIdRecursive(List<T> tree, Long targetId) {
        if (tree == null || tree.isEmpty() || targetId == null) {
            return new ArrayList<>();
        }

        for (T node : tree) {
            // 如果找到目标节点，返回其子节点
            if (targetId.equals(node.getId())) {
                return node.getChildren() != null ? node.getChildren() : new ArrayList<>();
            }

            // 递归搜索子节点
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                List<T> result = findChildrenByIdRecursive(node.getChildren(), targetId);
                if (!result.isEmpty()) {
                    return result;
                }
            }
        }

        // 未找到指定ID的节点
        return new ArrayList<>();
    }


    /**
     * 查询普通角色菜单功能权限
     * @param roleId
     * @param parentId
     * @return
     */
    public List<RoleMenusRespVo> getRoleMenuTree(Long roleId, Long parentId) {
        List<MenuTreeRespVo> menuTree = this.getMenuTree(parentId, roleId);
        List<RoleMenusRespVo> getMenusList = new ArrayList<>();

        for (MenuTreeRespVo roleMenuVo : menuTree) {
            if (roleMenuVo.getMenuType().equals(BaseConstant.MENU_TYPE_M)) {
                List<MenuTreeRespVo> rootRoleMenuList = roleMenuVo.getChildren();
                for (MenuTreeRespVo rootRoleMenu : rootRoleMenuList) {
                    if (rootRoleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                        getMenusList.add(this.buildRoleMenusRespVoList(rootRoleMenu));
                    }
                }
            } else if (roleMenuVo.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                getMenusList.add(this.buildRoleMenusRespVoList(roleMenuVo));
            }
        }

        //超管时 全部可见
        if (roleId == null) {
            getMenusList.forEach(x -> x.setIsSelect(3));
        }
        return getMenusList;
    }

    /**
     * 构建数据
     * @param rootRoleMenu
     * @return
     */
    public RoleMenusRespVo buildRoleMenusRespVoList(MenuTreeRespVo rootRoleMenu) {

        RoleMenusRespVo roleMenusRespVo = new RoleMenusRespVo();
        roleMenusRespVo.setName(rootRoleMenu.getPathKey());
        //如果是菜单
        List<String> children = new ArrayList<>();
        List<MenuTreeRespVo> fRoleMenu = rootRoleMenu.getChildren();
        for (MenuTreeRespVo roleMenu : fRoleMenu) {
            if (roleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_F)) {
                children.add(roleMenu.getPathKey());
            } else if (roleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                roleMenusRespVo.setName(roleMenu.getPathKey());
                List<MenuTreeRespVo> fr = roleMenu.getChildren();
                for (MenuTreeRespVo frvo : fr) {
                    if (frvo.getMenuType().equals(BaseConstant.MENU_TYPE_F)) {
                        children.add(frvo.getPathKey());
                    }
                }
            }
        }
        roleMenusRespVo.setChildren(children);
        return roleMenusRespVo;
    }


    /**
     * 查询普通角色菜单数据权限
     * @param roleId
     * @param parentId
     * @return
     */
    public List<RoleDataScopeMenusRespVo> getRoleDataSMenuTree(Long roleId, Long parentId) {
        List<RoleMenuVo> roleMenusList = sysMenuMapper.getRoleMenusDataS(parentId);
        if (CollectionUtil.isEmpty(roleMenusList)) {
            return Collections.EMPTY_LIST;
        }
        roleMenusList.forEach(x -> x.setIsSelect(roleId == null ? 3 : 0));

        //目录菜单
        List<Long> menuIds = roleMenusList.stream().filter(x -> x.getMenuType().equals(BaseConstant.MENU_TYPE_M)).map(RoleMenuVo::getMenuId).distinct().collect(Collectors.toList());
        Map<Long, List<SysMenu>> menuMap = CollectionUtil.isNotEmpty(menuIds) ? sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>().in(SysMenu::getParentId, menuIds)).stream().collect(Collectors.groupingBy(SysMenu::getParentId)) : Collections.EMPTY_MAP;
        List<SysMenu> rootRoleMenuList = null;

        Map<Long, Integer> dataScopeMap = Collections.EMPTY_MAP;
        if (roleId != null) {
            //菜单id
            List<Long> menuIdByC = roleMenusList.stream().filter(x -> x.getMenuType().equals(BaseConstant.MENU_TYPE_C)).map(RoleMenuVo::getMenuId).distinct().collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(menuMap)) {
                //二级菜单的id列表
                List<Long> menuIdByCAndSencond = menuMap.values().stream().flatMap(List::stream).filter(x -> x.getMenuType().equals(BaseConstant.MENU_TYPE_C)).map(SysMenu::getMenuId).distinct().collect(Collectors.toList());
                menuIdByC.addAll(menuIdByCAndSencond);
            }
            menuIdByC = menuIdByC.stream().filter(x -> x != null).distinct().collect(Collectors.toList());

            //菜单id对应数据权限
            dataScopeMap = CollectionUtil.isNotEmpty(menuIdByC) ? sysRoleMenuDataScopeMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDataScope>()
                    .eq(SysRoleMenuDataScope::getRoleId, roleId)
                    .in(SysRoleMenuDataScope::getMenuId, menuIdByC)
            ).stream().collect(Collectors.toMap(SysRoleMenuDataScope::getMenuId, s -> Optional.ofNullable(s.getDataScope()).orElse(0))) : Collections.EMPTY_MAP;
        }

        List<RoleDataScopeMenusRespVo> getMenusList = new ArrayList<>();
        for (RoleMenuVo roleMenuVo : roleMenusList) {
            if (roleMenuVo.getMenuType().equals(BaseConstant.MENU_TYPE_M)) {
                rootRoleMenuList = menuMap.get(roleMenuVo.getMenuId());
                if (CollectionUtil.isEmpty(rootRoleMenuList)) {
                    continue;
                }
                for (SysMenu rootRoleMenu : rootRoleMenuList) {
                    if (rootRoleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {

                        RoleDataScopeMenusRespVo roleMenusRespVo = new RoleDataScopeMenusRespVo();
                        if (roleId == null) {
                            roleMenusRespVo.setIsSelect(3);
                        } else {
                            Integer dataS = dataScopeMap.get(rootRoleMenu.getMenuId());
                            roleMenusRespVo.setIsSelect(dataS == null ? 0 : dataS);
                        }

                        roleMenusRespVo.setName(rootRoleMenu.getPathKey());
                        getMenusList.add(roleMenusRespVo);
                    }

                }
            } else if (roleMenuVo.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                RoleDataScopeMenusRespVo roleMenusRespVo = new RoleDataScopeMenusRespVo();
                if (roleId == null) {
                    roleMenusRespVo.setIsSelect(3);
                } else {
                    Integer dataS = dataScopeMap.get(roleMenuVo.getMenuId());
                    roleMenusRespVo.setIsSelect(dataS == null ? 0 : dataS);
                }
                roleMenusRespVo.setName(roleMenuVo.getPathKey());
                getMenusList.add(roleMenusRespVo);
            }
        }
        return getMenusList;
    }


    /**
     * 查询超管菜单功能权限
     * @param parentId
     * @return
     */
    public List<RoleMenusRespVo> getAdminRoleMenuTree(Long parentId) {
        List<RoleMenuVo> roleMenusList = sysMenuMapper.getAdminRoleMenus(parentId);
        List<RoleMenusRespVo> getMenusList = new ArrayList<>();
        for (RoleMenuVo roleMenuVo : roleMenusList) {
            if (roleMenuVo.getMenuType().equals(BaseConstant.MENU_TYPE_M)) {
                List<RoleMenuVo> rootRoleMenuList = sysMenuMapper.getAdminRoleMenus(roleMenuVo.getMenuId());
                for (RoleMenuVo rootRoleMenu : rootRoleMenuList) {
                    if (rootRoleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                        RoleMenusRespVo roleMenusRespVo = new RoleMenusRespVo();
                        roleMenusRespVo.setIsSelect(rootRoleMenu.getIsSelect());
                        roleMenusRespVo.setName(rootRoleMenu.getPathKey());
                        //如果是菜单
                        List<String> children = new ArrayList<>();
                        List<RoleMenuVo> fRoleMenu = sysMenuMapper.getAdminRoleMenus(rootRoleMenu.getMenuId());
                        for (RoleMenuVo roleMenu : fRoleMenu) {
                            if (roleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_F)) {
                                children.add(roleMenu.getPathKey());
                            } else if (roleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                                roleMenusRespVo.setIsSelect(roleMenu.getIsSelect());
                                roleMenusRespVo.setName(roleMenu.getPathKey());
                                List<RoleMenuVo> fr = sysMenuMapper.getAdminRoleMenus(roleMenu.getMenuId());
                                for (RoleMenuVo frvo : fr) {
                                    if (frvo.getMenuType().equals(BaseConstant.MENU_TYPE_F)) {
                                        children.add(frvo.getPathKey());
                                    }
                                }
                            }
                        }
                        roleMenusRespVo.setChildren(children);
                        getMenusList.add(roleMenusRespVo);
                    }

                }
            } else if (roleMenuVo.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                RoleMenusRespVo roleMenusRespVo = new RoleMenusRespVo();
                roleMenusRespVo.setIsSelect(roleMenuVo.getIsSelect());
                roleMenusRespVo.setName(roleMenuVo.getPathKey());
                //如果是菜单
                List<String> children = new ArrayList<>();
                List<RoleMenuVo> fRoleMenu = sysMenuMapper.getAdminRoleMenus(roleMenuVo.getMenuId());
                for (RoleMenuVo roleMenu : fRoleMenu) {
                    if (roleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_F)) {
                        children.add(roleMenu.getPathKey());
                    } else if (roleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                        roleMenusRespVo.setIsSelect(roleMenu.getIsSelect());
                        roleMenusRespVo.setName(roleMenu.getPathKey());
                        List<RoleMenuVo> fr = sysMenuMapper.getAdminRoleMenus(roleMenu.getMenuId());
                        for (RoleMenuVo frvo : fr) {
                            if (frvo.getMenuType().equals(BaseConstant.MENU_TYPE_F)) {
                                children.add(frvo.getPathKey());
                            }
                        }
                    }
                }
                roleMenusRespVo.setChildren(children);
                getMenusList.add(roleMenusRespVo);
            }
        }
        return getMenusList;
    }


    /**
     * 查询超管菜单数据权限
     * @param parentId
     * @return
     */
    public List<RoleDataScopeMenusRespVo> getAdminRoleDataSMenuTree(Long parentId) {
        List<RoleMenuVo> roleMenusList = sysMenuMapper.getAdminRoleMenus(parentId);
        if (CollectionUtil.isEmpty(roleMenusList)) {
            return Collections.EMPTY_LIST;
        }

        List<Long> menuIds = roleMenusList.stream().filter(x -> x.getMenuType().equals(BaseConstant.MENU_TYPE_M)).map(RoleMenuVo::getMenuId).distinct().collect(Collectors.toList());
        Map<Long, List<SysMenu>> menuMap = CollectionUtil.isNotEmpty(menuIds) ? sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>().in(SysMenu::getParentId, menuIds)).stream().collect(Collectors.groupingBy(SysMenu::getParentId)) : Collections.EMPTY_MAP;
        List<SysMenu> rootRoleMenuList = null;

        List<RoleDataScopeMenusRespVo> getMenusList = new ArrayList<>();
        for (RoleMenuVo roleMenuVo : roleMenusList) {
            if (roleMenuVo.getMenuType().equals(BaseConstant.MENU_TYPE_M)) {
                rootRoleMenuList = menuMap.get(roleMenuVo.getMenuId());
                if (CollectionUtil.isEmpty(rootRoleMenuList)) {
                    continue;
                }
                for (SysMenu rootRoleMenu : rootRoleMenuList) {
                    if (rootRoleMenu.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                        RoleDataScopeMenusRespVo roleMenusRespVo = new RoleDataScopeMenusRespVo();
                        roleMenusRespVo.setIsSelect(3);
                        roleMenusRespVo.setName(rootRoleMenu.getPathKey());
                        getMenusList.add(roleMenusRespVo);
                    }

                }
            } else if (roleMenuVo.getMenuType().equals(BaseConstant.MENU_TYPE_C)) {
                RoleDataScopeMenusRespVo roleMenusRespVo = new RoleDataScopeMenusRespVo();
                roleMenusRespVo.setIsSelect(roleMenuVo.getIsSelect());
                roleMenusRespVo.setName(roleMenuVo.getPathKey());
                getMenusList.add(roleMenusRespVo);
            }
        }
        return getMenusList;
    }


    @Override
    public int addRoleMenu(AddRoleMenuReqVo reqVo) {
        Long roleId = reqVo.getRoleId();
        SysRole sr = sysRoleMapper.queryById(roleId);
        if(!StringUtils.isEmpty(sr.getRoleKey())&& sr.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)){
            throw new BaseServiceException(ExceptionEnum.ADMIN_ROLE_UPDATE_ERROR);
        }
        List<RoleMenuReqVo> menuList = reqVo.getMenuList();

        List<Long> menuIds =sysRoleMenuMapper.getMenuIdByParentId(reqVo.getRootId());
        //删除掉所有的角色的菜单
        sysRoleMenuMapper.deleteRoleMenus(roleId,menuIds);
        Map<String,SysRoleMenu> insertMap = new HashMap<>();
        //添加角色权限到集合
        addRoleMenuTree(menuList, roleId, insertMap);
        //批量添加入库
        if (!CollectionUtils.isEmpty(insertMap)) {
            log.info("insertMap:{}", JsonUtils.toJson(insertMap));
            List<SysRoleMenu> insertList =  new ArrayList<>();
            for(String key: insertMap.keySet()){
                insertList.add(insertMap.get(key));
            }
            sysRoleMenuMapper.batchInsert(insertList);
        }
        return 0;
    }

    @Override
    public int addRoleMenuDataScope(AddRoleMenuDataSReqVo reqVo) {
        Long roleId = reqVo.getRoleId();
        SysRole sr = sysRoleMapper.queryById(roleId);
        if(!StringUtils.isEmpty(sr.getRoleKey())&& sr.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)){
            throw new BaseServiceException(ExceptionEnum.ADMIN_ROLE_UPDATE_ERROR);
        }
        List<RoleMenuDataSReqVo>  menuDataSList = reqVo.getActions();
        for(RoleMenuDataSReqVo dataS: menuDataSList){
            SysMenu menu = sysMenuMapper.queryMenuByPathKey(dataS.getName());
            if(sysRoleMenuMapper.queryByMenuIdAndRoleId(roleId,menu.getMenuId())>0) {
                sysRoleMenuMapper.updateRoleMenuDataS(roleId, menu.getMenuId(), dataS.getIsSelect());
            }else {
                SysRoleMenuDataScope sysRoleMenuDataScope = new SysRoleMenuDataScope();
                sysRoleMenuDataScope.setRoleId(roleId);
                sysRoleMenuDataScope.setMenuId(menu.getMenuId());
                sysRoleMenuDataScope.setDataScope(dataS.getIsSelect());
                sysRoleMenuDataScopeMapper.insert(sysRoleMenuDataScope);
            }
        }
        return 1;
    }

    public void addRoleMenuTree(List<RoleMenuReqVo> menuList, Long roleId, Map<String,SysRoleMenu> insertMap) {
        for (RoleMenuReqVo roleMenu : menuList) {
            String pathKey = roleMenu.getName();
            //获取角色权限的key对应的menuId
            SysMenu menu = sysMenuMapper.queryMenuByPathKey(pathKey);
            Long menuId = menu.getMenuId();
            Long parentId = menu.getParentId();

            getMenuParent(parentId, roleId, insertMap);
            SysRoleMenu sm = new SysRoleMenu();
            sm.setRoleId(roleId);
            sm.setMenuId(menuId);
            sm.setCreateBy(request.getHeader("userId"));
            insertMap.put(roleId+"_"+menuId,sm);
            if (!CollectionUtils.isEmpty(roleMenu.getChildren())) {
                for (String key : roleMenu.getChildren()) {
                    SysMenu chilrenMenu = sysMenuMapper.queryMenuByPathKey(key);
                    Long childrenMenuId = chilrenMenu.getMenuId();
                    SysRoleMenu childrenSysRoleMenu = new SysRoleMenu();
                    childrenSysRoleMenu.setRoleId(roleId);
                    childrenSysRoleMenu.setMenuId(childrenMenuId);
                    insertMap.put(roleId+"_"+childrenMenuId,childrenSysRoleMenu);
                }
            }
        }
    }

    public void getMenuParent(Long parentId, Long roleId, Map<String,SysRoleMenu> insertMap) {
        SysMenu sysMenu = sysMenuMapper.queryMenuById(parentId);
        if (sysMenu.getParentId() == BaseConstant.MENU_ROOT_ID) {
            SysRoleMenu sm = new SysRoleMenu();
            sm.setRoleId(roleId);
            sm.setMenuId(sysMenu.getMenuId());
            insertMap.put(roleId+"_"+sysMenu.getMenuId(),sm);
            return;
        } else {
            SysRoleMenu sm = new SysRoleMenu();
            sm.setRoleId(roleId);
            sm.setMenuId(sysMenu.getMenuId());
            insertMap.put(roleId+"_"+sysMenu.getMenuId(),sm);
            getMenuParent(sysMenu.getParentId(), roleId, insertMap);
        }
    }


    @Override
    public List<GetMenuTreeRespVo> getMenuTrees() {
        return getMenuTree(BaseConstant.MENU_ROOT_ID);
    }


    public List<GetMenuTreeRespVo> getMenuTree(Long parentId) {
        List<SysMenu> menuList = sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .ne(SysMenu::getMenuId, parentId));
        if (CollectionUtil.isEmpty(menuList)) {
            return Collections.EMPTY_LIST;
        }

        menuList.forEach(x -> {
            if (x.getOrderNum() == null) {
                x.setOrderNum(Integer.MAX_VALUE);
            }
        });

        menuList.sort(Comparator.comparing(SysMenu::getOrderNum));

        List<GetMenuTreeRespVo> list = BeanUtil.copyToList(menuList, GetMenuTreeRespVo.class);
        list.forEach(x -> x.setId(x.getMenuId()));

        List<GetMenuTreeRespVo> tree = ForestNodeMerger.merge(list);
        return tree.stream().filter(x -> ObjectUtil.equals(x.getParentId(), parentId)).collect(Collectors.toList());
    }

    @Override
    public void addMenu(AddMenuReqVo reqVo) {
        String menuType = reqVo.getMenuType();
        Long parentMenuId = reqVo.getParentMenuId();
        List<MenuReqVo> menuList = reqVo.getMenuList();
        List<SysMenu> childMenu = new ArrayList<>();
        for (MenuReqVo menuReqVo : menuList) {
            SysMenu sysMenu = new SysMenu();
            sysMenu.setMenuName(menuReqVo.getMenuName());
            sysMenu.setMenuType(menuType);
            sysMenu.setPath(menuReqVo.getPath());
            sysMenu.setPathKey(menuReqVo.getPathKey());
            sysMenu.setParentId(parentMenuId);
            sysMenu.setCreateBy(request.getHeader("userId"));
            childMenu.add(sysMenu);
        }
        sysMenuMapper.batchInsert(childMenu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMenu(Long menuId) {
        SysMenu sysMenu = new SysMenu();
        sysMenu.setMenuId(menuId);
        try {
            sysRoleMenuMapper.deleteRoleMenu(null, menuId);
            return sysMenuMapper.deleteById(sysMenu);
        }catch (Exception e){
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public List<UserMenuRespVo> getUserMenu() {
        String userId = request.getHeader("userId");
        SysUser sysUser = sysUserService.queryById(userId);
        String deptId =null;
        if(sysUser!=null) {
            deptId =sysUser.getDeptId();
        }
        boolean isAdmin = sysRoleService.isAdmin(userId, deptId);
        if (isAdmin) {
            return getAdminUserMenuTree(BaseConstant.MENU_ROOT_ID);
        } else {
            return getUserMenuTree(BaseConstant.MENU_ROOT_ID, userId, deptId);
        }
    }


    public List<UserMenuRespVo> getAdminUserMenuTree(Long parentId) {
        List<SysMenu> menus = sysMenuMapper.getAdminUserMenus(parentId);
        List<UserMenuRespVo> getMenusList = new ArrayList<>();
        for (SysMenu sysMenu : menus) {
            UserMenuRespVo userMenuRespVo = new UserMenuRespVo();
            userMenuRespVo.setMenuId(sysMenu.getMenuId());
            userMenuRespVo.setMenuName(sysMenu.getMenuName());
            userMenuRespVo.setPathKey(sysMenu.getPathKey());
            userMenuRespVo.setPath(sysMenu.getPath());
            userMenuRespVo.setMenuType(sysMenu.getMenuType());
            List<UserMenuRespVo> childrenMenus = getAdminUserMenuTree(sysMenu.getMenuId());
            userMenuRespVo.setChildren(childrenMenus);
            getMenusList.add(userMenuRespVo);
        }
        return getMenusList;
    }


//    public List<UserMenuRespVo> getAdminUserMenuFunctionTree(Long parentId) {
//        List<SysMenu> menus = sysMenuMapper.getAdminUserMenusFunction(parentId);
//        List<UserMenuRespVo> getMenusList = new ArrayList<>();
//        for (SysMenu sysMenu : menus) {
//            UserMenuRespVo userMenuRespVo = new UserMenuRespVo();
//            userMenuRespVo.setMenuId(sysMenu.getMenuId());
//            userMenuRespVo.setMenuName(sysMenu.getMenuName());
//            userMenuRespVo.setPathKey(sysMenu.getPathKey());
//            userMenuRespVo.setPath(sysMenu.getPath());
//            userMenuRespVo.setMenuType(sysMenu.getMenuType());
//            List<UserMenuRespVo> childrenMenus = getAdminUserMenuFunctionTree(sysMenu.getMenuId());
//            userMenuRespVo.setChildren(childrenMenus);
//            getMenusList.add(userMenuRespVo);
//        }
//        return getMenusList;
//    }


    public List<UserMenuRespVo> getUserMenuTree(Long parentId, String userId, String deptId) {
        List<SysMenu> menus = sysMenuMapper.getUserMenus(parentId, userId, deptId);
        List<UserMenuRespVo> getMenusList = new ArrayList<>();
        for (SysMenu sysMenu : menus) {
            UserMenuRespVo userMenuRespVo = new UserMenuRespVo();
            userMenuRespVo.setMenuId(sysMenu.getMenuId());
            userMenuRespVo.setMenuName(sysMenu.getMenuName());
            userMenuRespVo.setPathKey(sysMenu.getPathKey());
            userMenuRespVo.setPath(sysMenu.getPath());
            userMenuRespVo.setMenuType(sysMenu.getMenuType());
            List<UserMenuRespVo> childrenMenus = getUserMenuTree(sysMenu.getMenuId(), userId, deptId);
            userMenuRespVo.setChildren(childrenMenus);
            getMenusList.add(userMenuRespVo);
        }
        return getMenusList;
    }

    public List<UserMenuRespVo> getUserMenuFunctioniTree(Long parentId, String userId, String deptId) {
        List<SysMenu> menus = sysMenuMapper.getUserMenusFunction(parentId, userId, deptId);
        List<UserMenuRespVo> getMenusList = new ArrayList<>();
        for (SysMenu sysMenu : menus) {
            UserMenuRespVo userMenuRespVo = new UserMenuRespVo();
            userMenuRespVo.setMenuId(sysMenu.getMenuId());
            userMenuRespVo.setMenuName(sysMenu.getMenuName());
            userMenuRespVo.setPathKey(sysMenu.getPathKey());
            userMenuRespVo.setPath(sysMenu.getPath());
            userMenuRespVo.setMenuType(sysMenu.getMenuType());
            List<UserMenuRespVo> childrenMenus = getUserMenuFunctioniTree(sysMenu.getMenuId(), userId, deptId);
            userMenuRespVo.setChildren(childrenMenus);
            getMenusList.add(userMenuRespVo);
        }
        return getMenusList;
    }

    @Override
    public List<String> getMenuFuntion() {
        String userId = request.getHeader("userId");
        SysUser sysUser = sysUserService.queryById(userId);
        String deptId =null;
        if(sysUser!=null){
            deptId = sysUser.getDeptId();
        }
        boolean isAdmin = sysRoleService.isAdmin(userId, deptId);
        if (isAdmin) {
            return sysMenuMapper.getAdminUserMenusFunction();
        } else {
            return sysMenuMapper.getUserFunction(userId, deptId);
        }
    }

    @Override
    public List<SysMenu> getUserMenusFunction(Long parentId, String userId, String deptId) {
        return sysMenuMapper.getUserMenusFunction(parentId, userId, deptId);
    }

    @Override
    public List<SysMenu> getUserDataScopeMenusFunction(Long parentId, String userId, String deptId) {
        return sysMenuMapper.getUserDataScopeMenusFunction(parentId,userId,deptId);
    }

    @Override
    public Integer queryUserMaxDataScope(String userId, Long menuId, String deptId) {
        return sysMenuMapper.queryUserMaxDataScope(userId, menuId, deptId);
    }

    @Override
    public List<MenuPermissionRespVo> menuPermissionList(Long roleId, Long rootId) {

        //1、获取所有菜单列表
        List<SysMenu> menuList = sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .ne(SysMenu::getMenuId, BaseConstant.MENU_ROOT_ID));
        if (CollectionUtil.isEmpty(menuList)) {
            return Collections.EMPTY_LIST;
        }

        menuList.forEach(x -> {
            if (x.getOrderNum() == null) {
                x.setOrderNum(Integer.MAX_VALUE);
            }
        });

        List<MenuPermissionRespVo> menusTreeRespList = menuList.stream().map(x -> {
            MenuPermissionRespVo menuPermissionRespVo = new MenuPermissionRespVo();
            menuPermissionRespVo.setId(x.getMenuId());
            menuPermissionRespVo.setParentId(x.getParentId());
            menuPermissionRespVo.setMenuName(x.getMenuName());
            menuPermissionRespVo.setDataSelection(x.getDataSelection());
            menuPermissionRespVo.setMenuType(x.getMenuType());
            menuPermissionRespVo.setOrderNum(x.getOrderNum());
            return menuPermissionRespVo;
        }).collect(Collectors.toList());


        //2、所有数据权限部分
        List<String> dictTypeCodes = Arrays.asList("DATA_SCOPE_SELECT_DESPONS,DATA_SCOPE_SELECT_CREATEBY,DATA_SCOPE_SELECT_ALL,DATA_SCOPE_SELECT_HEAD,DATA_SCOPE_SELECT_DESP_BUSIN".split(","));
        List<SysDictItem> dictItemList = sysDictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .in(SysDictItem::getDictTypeCode, dictTypeCodes));
        if (CollectionUtil.isEmpty(dictItemList)) {
            return Collections.EMPTY_LIST;
        }
        Map<String, List<Map<String, String>>> sysDictMap = BeanUtil.copyToList(dictItemList, SysDictItemRespVo.class).stream()
                .collect(Collectors.groupingBy(
                        SysDictItemRespVo::getDictTypeCode,
                        Collectors.mapping(x -> {
                            Map<String, String> dataScopeMap = new HashMap<>();
                            dataScopeMap.put("label", x.getDictItemName());
                            dataScopeMap.put("value", x.getDictItemValue());
                            return dataScopeMap;
                        }, Collectors.toList())
                ));

        for (MenuPermissionRespVo respVo : menusTreeRespList) {
            String menuType = respVo.getMenuType();
            String dataSelection = respVo.getDataSelection();
            //如果是菜单
            if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("respons")) {
                respVo.setDataSelectArr(sysDictMap.get("DATA_SCOPE_SELECT_DESPONS"));
            } else if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("createby")) {
                respVo.setDataSelectArr(sysDictMap.get("DATA_SCOPE_SELECT_CREATEBY"));
            } else if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("all")) {
                respVo.setDataSelectArr(sysDictMap.get("DATA_SCOPE_SELECT_ALL"));
            } else if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("head")) {
                respVo.setDataSelectArr(sysDictMap.get("DATA_SCOPE_SELECT_HEAD"));
            } else if (menuType.equals(BaseConstant.MENU_TYPE_C) && !StringUtils.isEmpty(dataSelection) && dataSelection.equals("respons_business")) {
                respVo.setDataSelectArr(sysDictMap.get("DATA_SCOPE_SELECT_DESP_BUSIN"));
            }
        }

        //3、当前角色可见的菜单
        List<SysRoleMenu> sysRoleMenus = sysRoleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>().select(SysRoleMenu::getMenuId).eq(SysRoleMenu::getRoleId, roleId));
        List<Long> menuIds = sysRoleMenus.stream().map(SysRoleMenu::getMenuId).distinct().collect(Collectors.toList());

        for (MenuPermissionRespVo respVo : menusTreeRespList) {
            if (menuIds.contains(respVo.getId())) {
                //当前角色是否可见菜单
                respVo.setMenuSelect(true);
            }else {
                respVo.setMenuSelect(false);
            }
        }

        SysRole sysRole = sysRoleMapper.queryById(roleId);
        if (sysRole == null) {
            throw new BaseServiceException(ExceptionEnum.ROLE_NOTEXISTIS_ERROR);
        }

        //超管时 全部可见
        if (!StringUtils.isEmpty(sysRole.getRoleKey()) && sysRole.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)) {
            menusTreeRespList.forEach(x -> {
                x.setIsSelect(3);
                x.setMenuSelect(true);
            });
        }

        //4、菜单排序 转换为树
        menusTreeRespList.sort(Comparator.comparing(MenuPermissionRespVo::getOrderNum));
        menusTreeRespList = ForestNodeMerger.merge(menusTreeRespList);

        //只查找指定节点树
        menusTreeRespList = this.findChildrenByIdRecursive(menusTreeRespList, rootId);

        //数转list 过滤目录，再list转树
        menusTreeRespList = ForestNodeMerger.treeToList(menusTreeRespList, MenuPermissionRespVo.class).stream().filter(x -> !x.getMenuType().equals(BaseConstant.MENU_TYPE_M)).distinct().collect(Collectors.toList());
        menusTreeRespList.forEach(x -> x.setChildren(null));
        menusTreeRespList = ForestNodeMerger.merge(menusTreeRespList);

        //赋值目录名称
        List<Long> parentIds = menusTreeRespList.stream().map(MenuPermissionRespVo::getParentId).distinct().collect(Collectors.toList());
        Map<Long, String> menuNameMap = sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>().in(SysMenu::getMenuId, parentIds)).stream().collect(Collectors.toMap(SysMenu::getMenuId, SysMenu::getMenuName));
        menusTreeRespList.forEach(x -> {
            if (!ObjectUtil.equal(rootId, x.getParentId())) {
                x.setParentName(menuNameMap.get(x.getParentId()));
            }
        });

        //5、当前角色菜单数据权限
        List<Long> menuIdByC = menusTreeRespList.stream().filter(x -> x.getMenuType().equals(BaseConstant.MENU_TYPE_C)).map(MenuPermissionRespVo::getId).collect(Collectors.toList());
        //菜单id对应数据权限
        Map<Long, Integer> dataScopeMap = CollectionUtil.isNotEmpty(menuIdByC) ? sysRoleMenuDataScopeMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDataScope>()
                .eq(SysRoleMenuDataScope::getRoleId, roleId)
                .in(SysRoleMenuDataScope::getMenuId, menuIdByC)
        ).stream().collect(Collectors.toMap(SysRoleMenuDataScope::getMenuId, s -> Optional.ofNullable(s.getDataScope()).orElse(0))) : Collections.EMPTY_MAP;

        menusTreeRespList.forEach(x -> {
            if (!ObjectUtil.equal(x.getIsSelect(), 3)) {
                Integer dataS = dataScopeMap.get(x.getId());
                x.setSelectPermission((dataS == null ? 0 : dataS));
            } else {
                x.setSelectPermission(3);
            }
        });
        return menusTreeRespList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean submitMenuPermission(MenuPermissionSubmitReqVo reqVo) {
        Long roleId = reqVo.getRoleId();
        SysRole sysRole = sysRoleMapper.queryById(roleId);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(sysRole.getRoleKey()) && sysRole.getRoleKey().equals(BaseConstant.ADMIN_ROLE_ROLE_KEY)) {
            throw new BaseServiceException(ExceptionEnum.ADMIN_ROLE_UPDATE_ERROR);
        }

        //1、删除当前角色在所选祖菜单下的所有菜单权限
        List<Long> menuIds = sysRoleMenuMapper.getMenuIdByParentId(reqVo.getRootId());
        sysRoleMenuMapper.deleteRoleMenus(roleId, menuIds);

        if (CollectionUtil.isNotEmpty(reqVo.getScopeList())) {
            //2、保存角色-菜单
            //父id，查出链路 全部添加，子id 正常添加
            menuIds.clear();
            menuIds = new ArrayList<>();
            for (MenuPermissionSubmitReqVo.MenuPermissionScope scope : reqVo.getScopeList()) {
                menuIds.addAll(sysRoleMenuMapper.getParentIdByMenuId(scope.getMenuId()));
                menuIds.add(scope.getMenuId());
                if (CollectionUtil.isNotEmpty(scope.getChildMenuIds())) {
                    menuIds.addAll(scope.getChildMenuIds());
                }
            }

            menuIds = menuIds.stream().distinct().filter(x -> x != BaseConstant.MENU_ROOT_ID).collect(Collectors.toList());
            List<SysRoleMenu> sysRoleMenuList = menuIds.stream().map(x -> {
                SysRoleMenu sysRoleMenu = new SysRoleMenu();
                sysRoleMenu.setMenuId(x);
                sysRoleMenu.setRoleId(reqVo.getRoleId());
                sysRoleMenu.setCreateBy(reqVo.getUserId());
                return sysRoleMenu;
            }).collect(Collectors.toList());
            sysRoleMenuMapper.batchInsert(sysRoleMenuList);
        }

        if (CollectionUtil.isNotEmpty(reqVo.getDataScopeList())) {
            //3、保存角色菜单-权限
            List<Long> ids = reqVo.getDataScopeList().stream().map(MenuPermissionSubmitReqVo.DataScope::getMenuId).distinct().collect(Collectors.toList());
            Map<Long, SysRoleMenuDataScope> roleMenuDataScopeMap = sysRoleMenuDataScopeMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDataScope>().eq(SysRoleMenuDataScope::getRoleId, reqVo.getRoleId()).in(SysRoleMenuDataScope::getMenuId, ids)).stream().collect(Collectors.toMap(SysRoleMenuDataScope::getMenuId, Function.identity()));
            List<SysRoleMenuDataScope> menuDataScopeList = new ArrayList<>();
            SysRoleMenuDataScope sysRoleMenuDataScope = null;
            for (MenuPermissionSubmitReqVo.DataScope scope : reqVo.getDataScopeList()) {
                if (roleMenuDataScopeMap.containsKey(scope.getMenuId())) {
                    //更新数据
                    sysRoleMenuMapper.updateRoleMenuDataS(roleId, scope.getMenuId(), scope.getSelectPermission());
                } else {
                    sysRoleMenuDataScope = new SysRoleMenuDataScope();
                    sysRoleMenuDataScope.setMenuId(scope.getMenuId());
                    sysRoleMenuDataScope.setRoleId(reqVo.getRoleId());
                    sysRoleMenuDataScope.setDataScope(scope.getSelectPermission());
                    sysRoleMenuDataScope.setCreateBy(reqVo.getUserId());
                    menuDataScopeList.add(sysRoleMenuDataScope);
                }
            }
            //新增数据
            if (CollectionUtil.isNotEmpty(menuDataScopeList)) {
                sysRoleMenuDataScopeMapper.insert(menuDataScopeList);
            }
        }


        return true;
    }
}

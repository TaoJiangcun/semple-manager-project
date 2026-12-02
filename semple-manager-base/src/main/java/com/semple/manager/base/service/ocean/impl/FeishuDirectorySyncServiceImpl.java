package com.semple.manager.base.service.ocean.impl;

import com.semple.manager.base.bean.ocean.SysDept;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.mapper.ocean.SysDeptMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.FeishuDirectorySyncService;
import com.semple.manager.base.vo.req.FeishuDepartmentBatchSyncReqVo;
import com.semple.manager.base.vo.req.FeishuUserBatchSyncReqVo;
import com.semple.manager.base.vo.resp.FeishuDirectoryBatchSyncRespVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 飞书通讯录全量同步落库实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeishuDirectorySyncServiceImpl implements FeishuDirectorySyncService {

    private static final String ROOT_DEPARTMENT_ID = "0";
    private static final String DEFAULT_GENDER = "CONFIDENTIALITY";
    private static final String DEFAULT_USER_STATUS = "EMPLOYED";

    private final SysDeptMapper sysDeptMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FeishuDirectoryBatchSyncRespVo syncDepartments(FeishuDepartmentBatchSyncReqVo reqVo) {
        FeishuDirectoryBatchSyncRespVo result = new FeishuDirectoryBatchSyncRespVo();
        if (reqVo == null || reqVo.getCorporateId() == null || CollectionUtils.isEmpty(reqVo.getDepartments())) {
            return result;
        }

        Map<String, SysDept> departmentMap = buildDepartmentMap(reqVo.getCorporateId());
        for (FeishuDepartmentBatchSyncReqVo.DepartmentItem item : reqVo.getDepartments()) {
            if (!StringUtils.hasLength(item.getOpenDepartmentId()) || !StringUtils.hasLength(item.getDepartmentName())) {
                result.addFailed();
                continue;
            }

            String parentId = resolveParentDepartmentId(item.getParentOpenDepartmentId(), departmentMap);
            if (parentId == null) {
                log.error("飞书全量同步部门失败，父部门不存在，corporateId={}, openDepartmentId={}, parentOpenDepartmentId={}",
                        reqVo.getCorporateId(), item.getOpenDepartmentId(), item.getParentOpenDepartmentId());
                result.addFailed();
                continue;
            }

            SysDept sysDept = departmentMap.get(item.getOpenDepartmentId());
            boolean created = sysDept == null;
            if (created) {
                sysDept = new SysDept();
                sysDept.setOpenDeptId(item.getOpenDepartmentId());
                sysDept.setCorporateId(reqVo.getCorporateId());
            }
            sysDept.setDeptName(item.getDepartmentName());
            sysDept.setParentDeptId(parentId);
            sysDept.setOrderNum(item.getOrderNum() == null ? 1 : item.getOrderNum());
            sysDept.setDeleted(Boolean.TRUE.equals(item.getDeleted()) ? 0 : 1);

            int affected = created ? sysDeptMapper.insert(sysDept) : sysDeptMapper.updateForDirectorySync(sysDept);
            if (affected != 1) {
                result.addFailed();
                continue;
            }
            departmentMap.put(sysDept.getOpenDeptId(), sysDept);
            if (created) {
                result.addCreated();
            } else {
                result.addUpdated();
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FeishuDirectoryBatchSyncRespVo syncUsers(FeishuUserBatchSyncReqVo reqVo) {
        FeishuDirectoryBatchSyncRespVo result = new FeishuDirectoryBatchSyncRespVo();
        if (reqVo == null || reqVo.getCorporateId() == null || CollectionUtils.isEmpty(reqVo.getUsers())) {
            return result;
        }

        Map<String, SysDept> departmentMap = buildDepartmentMap(reqVo.getCorporateId());
        Map<String, SysUser> userMap = buildUserMap(reqVo.getCorporateId());
        for (FeishuUserBatchSyncReqVo.UserItem item : reqVo.getUsers()) {
            if (!StringUtils.hasLength(item.getOpenUserId()) || !StringUtils.hasLength(item.getUserName())) {
                result.addFailed();
                continue;
            }

            String departmentId = resolveUserDepartmentId(item.getPrimaryOpenDepartmentId(), departmentMap);
            if (StringUtils.hasLength(item.getPrimaryOpenDepartmentId())
                    && !ROOT_DEPARTMENT_ID.equals(item.getPrimaryOpenDepartmentId()) && departmentId == null) {
                log.error("飞书全量同步用户失败，所属部门不存在，corporateId={}, openUserId={}, openDepartmentId={}",
                        reqVo.getCorporateId(), item.getOpenUserId(), item.getPrimaryOpenDepartmentId());
                result.addFailed();
                continue;
            }

            SysUser sysUser = userMap.get(item.getOpenUserId());
            boolean created = sysUser == null;
            if (created) {
                sysUser = new SysUser();
                sysUser.setOpenUserId(item.getOpenUserId());
                sysUser.setCorporateId(reqVo.getCorporateId());
            }
            sysUser.setUserName(item.getUserName());
            sysUser.setEmail(item.getEmail());
            sysUser.setMobile(item.getMobile());
            sysUser.setGender(StringUtils.hasLength(item.getGender()) ? item.getGender() : DEFAULT_GENDER);
            sysUser.setAvatar(item.getAvatar());
            sysUser.setDeptId(departmentId);
            sysUser.setStatus(StringUtils.hasLength(item.getStatus()) ? item.getStatus() : DEFAULT_USER_STATUS);
            sysUser.setDeleted(Boolean.TRUE.equals(item.getDeleted()) ? 0 : 1);

            int affected = created ? sysUserMapper.insert(sysUser) : sysUserMapper.updateForDirectorySync(sysUser);
            if (affected != 1) {
                result.addFailed();
                continue;
            }
            userMap.put(sysUser.getOpenUserId(), sysUser);
            if (created) {
                result.addCreated();
            } else {
                result.addUpdated();
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FeishuDirectoryBatchSyncRespVo syncDepartmentLeaders(FeishuDepartmentBatchSyncReqVo reqVo) {
        FeishuDirectoryBatchSyncRespVo result = new FeishuDirectoryBatchSyncRespVo();
        if (reqVo == null || reqVo.getCorporateId() == null || CollectionUtils.isEmpty(reqVo.getDepartments())) {
            return result;
        }

        Map<String, SysDept> departmentMap = buildDepartmentMap(reqVo.getCorporateId());
        Map<String, SysUser> userMap = buildUserMap(reqVo.getCorporateId());
        for (FeishuDepartmentBatchSyncReqVo.DepartmentItem item : reqVo.getDepartments()) {
            SysDept department = departmentMap.get(item.getOpenDepartmentId());
            if (department == null) {
                result.addFailed();
                continue;
            }
            if (StringUtils.hasLength(item.getLeaderOpenUserId())) {
                SysUser leader = userMap.get(item.getLeaderOpenUserId());
                if (leader == null) {
                    log.error("飞书全量同步部门负责人失败，用户不存在，corporateId={}, openDepartmentId={}, leaderOpenUserId={}",
                            reqVo.getCorporateId(), item.getOpenDepartmentId(), item.getLeaderOpenUserId());
                    result.addFailed();
                    continue;
                }
                department.setLeaderUserId(leader.getId());
            } else {
                department.setLeaderUserId(null);
            }
            if (sysDeptMapper.updateLeaderForDirectorySync(department) == 1) {
                result.addUpdated();
            } else {
                result.addFailed();
            }
        }
        return result;
    }

    private Map<String, SysDept> buildDepartmentMap(Long corporateId) {
        List<SysDept> departments = sysDeptMapper.selectAllByCorporateIdIncludeDeleted(corporateId);
        if (CollectionUtils.isEmpty(departments)) {
            return new HashMap<>();
        }
        Map<String, SysDept> result = new HashMap<>();
        departments.forEach(department -> result.put(department.getOpenDeptId(), department));
        return result;
    }

    private Map<String, SysUser> buildUserMap(Long corporateId) {
        List<SysUser> users = sysUserMapper.selectAllByCorporateIdIncludeDeleted(corporateId);
        if (CollectionUtils.isEmpty(users)) {
            return new HashMap<>();
        }
        Map<String, SysUser> result = new HashMap<>();
        users.forEach(user -> result.put(user.getOpenUserId(), user));
        return result;
    }

    private String resolveParentDepartmentId(String parentOpenDepartmentId, Map<String, SysDept> departmentMap) {
        if (!StringUtils.hasLength(parentOpenDepartmentId) || ROOT_DEPARTMENT_ID.equals(parentOpenDepartmentId)) {
            // 本地父部门字段非空，根部门使用“0”与表默认值保持一致。
            return ROOT_DEPARTMENT_ID;
        }
        SysDept parent = departmentMap.get(parentOpenDepartmentId);
        return parent == null ? null : parent.getId();
    }

    private String resolveUserDepartmentId(String openDepartmentId, Map<String, SysDept> departmentMap) {
        if (!StringUtils.hasLength(openDepartmentId) || ROOT_DEPARTMENT_ID.equals(openDepartmentId)) {
            return null;
        }
        SysDept department = departmentMap.get(openDepartmentId);
        return department == null ? null : department.getId();
    }
}

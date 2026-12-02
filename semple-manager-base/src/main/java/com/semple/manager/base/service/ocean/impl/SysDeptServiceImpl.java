package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.SysDept;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.mapper.ocean.SysDeptMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.SysDeptService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.resp.QuerySysDeptRespVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className DepartmentInfoServiceImpl
 * @date 2024/7/9
 * @description 部门信息serviceImpl
 */
@Service
@Slf4j
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Autowired
    private SysDeptMapper sysDeptMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public boolean insertSysDept(Map<String,Object> params) {
        Map<String, Object> dept = (Map<String, Object>) params.get("dept");
        LambdaQueryWrapper<SysDept> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDept::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                .eq(SysDept::getOpenDeptId,dept.get("open_department_id").toString());
        SysDept sysDept = sysDeptMapper.selectOne(queryWrapper);
        if (sysDept != null){
            // 更新逻辑
            return true;
        }
        sysDept = new SysDept();
        sysDept.setDeptName(dept.get("name").toString());
        sysDept.setOpenDeptId(dept.get("open_department_id").toString());
        if (dept.containsKey("parent_department_id") && !dept.get("parent_department_id").toString().equals("0")){
            LambdaQueryWrapper<SysDept> parentQueryWrapper = new LambdaQueryWrapper<>();
            parentQueryWrapper.eq(SysDept::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                    .eq(SysDept::getOpenDeptId,dept.get("parent_department_id").toString());
            SysDept parentDept = sysDeptMapper.selectOne(parentQueryWrapper);
            if (parentDept == null) {
                log.error("父部门不存在",params);
                return  false;
            }
            sysDept.setParentDeptId(parentDept.getId());
        }
        sysDept.setCorporateId(Long.parseLong(params.get("corporate").toString()));
        if(dept.containsKey("leader_user_id")){
            // 获取用户信息
            LambdaQueryWrapper<SysUser> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.eq(SysUser::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                    .eq(SysUser::getOpenUserId, dept.get("leader_user_id").toString());
            SysUser user = sysUserMapper.selectOne(userQueryWrapper);
            if (user == null) {
                log.error("部门负责人不存在", params);
                return false;
            }
           sysDept.setLeaderUserId(user.getId());
        }
        if (dept.containsKey("order")){
            sysDept.setOrderNum(Integer.parseInt(dept.get("order").toString()));
        }

        return sysDeptMapper.insert(sysDept) == 1;
    }

    @Override
    public boolean updateSysDept(Map<String, Object> params) {
        // 判断部门是否存
        //1获取第三方部门id
        Map<String, Object> newDept = (Map<String, Object>) params.get("dept");
        LambdaQueryWrapper<SysDept> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDept::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                .eq(SysDept::getOpenDeptId,newDept.get("open_department_id").toString());
        SysDept sysDept = sysDeptMapper.selectOne(queryWrapper);
        if (sysDept == null || CollectionUtils.isEmpty(newDept)){
            // 新增
            return true;
        }
        LambdaUpdateWrapper<SysDept> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysDept::getId, sysDept.getId());
        if (newDept.containsKey("name")){
            updateWrapper.set(SysDept::getDeptName, newDept.get("name").toString());
        }
        if (newDept.containsKey("parent_department_id")){
            if (newDept.get("parent_department_id").toString().equals("0")){
                updateWrapper.set(SysDept::getParentDeptId,"");
            } else{
                // 获取父部门记录
                LambdaQueryWrapper<SysDept> parentQueryWrapper = new LambdaQueryWrapper<>();
                parentQueryWrapper.eq(SysDept::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                        .eq(SysDept::getOpenDeptId,newDept.get("parent_department_id").toString());
                SysDept parentDept = sysDeptMapper.selectOne(parentQueryWrapper);
                if (parentDept == null) {
                    log.error("父部门不存在",params);
                    return  false;
                }
                updateWrapper.set(SysDept::getParentDeptId, parentDept.getId());
            }
        }

        if (!newDept.containsKey("leader_user_id")){
            updateWrapper.set(SysDept::getLeaderUserId,"");
        } else {
            // 获取用户信息
            LambdaQueryWrapper<SysUser> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.eq(SysUser::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                        .eq(SysUser::getOpenUserId, newDept.get("leader_user_id").toString());
            SysUser user = sysUserMapper.selectOne(userQueryWrapper);
            if (user == null) {
                log.error("部门负责人不存在", params);
                return false;
            }
            updateWrapper.set(SysDept::getLeaderUserId, user.getId());
        }

        if (newDept.containsKey("order")){
            updateWrapper.set(SysDept::getOrderNum, Integer.parseInt(newDept.get("order").toString()));
        }
        if (newDept.containsKey("status")){
            Map<String, Object> status = (Map<String, Object>) newDept.get("status");
            if (status.containsKey("is_deleted")&& Boolean.parseBoolean(status.get("is_deleted").toString())){
                updateWrapper.set(SysDept::getDeleted, 0);
            }
        }
        return sysDeptMapper.update(updateWrapper) == 1;
    }

    @Override
    public Page<QuerySysDeptRespVo> findSysDeptPage(Long corporateId,Integer pageIndex, Integer pageSize, String deptName) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        LambdaQueryWrapper<SysDept> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDept::getCorporateId, corporateId);
        if (StringUtils.hasLength(deptName)){
            queryWrapper.like(SysDept::getDeptName, deptName);
        }
        Page<SysDept> sysDeptPage = sysDeptMapper.selectPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
        List<QuerySysDeptRespVo> respVoList = sysDeptPage.getRecords().stream().map(sysDept -> {
            QuerySysDeptRespVo respVo = new QuerySysDeptRespVo();
            BeanUtils.copyProperties(sysDept, respVo);
            return respVo;
        }).collect(Collectors.toList());
        Page<QuerySysDeptRespVo> page = new Page<>(sysDeptPage.getCurrent(),sysDeptPage.getSize(),sysDeptPage.getTotal());
        page.setRecords(respVoList);
        return page;
    }

    @Override
    public List<String> findSubDepartmentIds(Long corporateId, String deptId) {
        List<String> subDepartmentIds = new ArrayList<>();
        subDepartmentIds.add(deptId);
        LambdaQueryWrapper<SysDept> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDept::getCorporateId, corporateId)
                .eq(SysDept::getParentDeptId, deptId);
        List<SysDept> subDepartments =sysDeptMapper.selectList(queryWrapper);
        for (SysDept subDepartment : subDepartments){
            subDepartmentIds.add(subDepartment.getId());
            findSubDepartmentIds(corporateId, subDepartment.getId());
        }
        return subDepartmentIds;
    }

    @Override
    public SysDept queryByLeaderUserId(String leaderUserId) {
        return sysDeptMapper.queryByLeaderUserId(leaderUserId);
    }

    @Override
    public List<SysDept> getNextlevelDept(String deptId) {
        return sysDeptMapper.getNextlevelDept(deptId);
    }
}

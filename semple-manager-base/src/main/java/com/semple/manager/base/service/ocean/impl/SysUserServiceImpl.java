package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.SysDept;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.mapper.ocean.SysDeptMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.SysUserService;
import com.semple.manager.base.vo.resp.QuerySysUserRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className UserInfoServiceImpl
 * @date 2024/7/9
 * @description 用户信息实现service
 */
@Slf4j
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysDeptMapper sysDeptMapper;
    @Autowired
    private RedisUtils redisUtils;

    @Override
    public boolean insertSysUser(Map<String, Object> params) {
        // 判断用户是佛存在，通过用户id第三方id和公司
        Map<String, Object> user = (Map<String, Object>) params.get("user");
        // 判断用户是否存在
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                .eq(SysUser::getOpenUserId, user.get("open_id").toString());
        SysUser sysUser = sysUserMapper.selectOne(queryWrapper);
        if (sysUser != null) {
            return false;
        }
        sysUser = new SysUser();
        sysUser.setOpenUserId(user.get("open_id").toString());
        if (user.containsKey("name") && !user.get("name").equals("")) {
            sysUser.setUserName(user.get("name").toString());
        }
        if (user.containsKey("email") && !user.get("email").equals("")) {
            sysUser.setEmail(user.get("email").toString());
        }
        if (user.containsKey("mobile") && !user.get("mobile").equals("")) {
            sysUser.setMobile(user.get("mobile").toString().substring(3));
        }
        if (user.containsKey("gender")) {
            int gender = Integer.parseInt(user.get("gender").toString());
            if (gender == 0 || gender == 3) {
                sysUser.setGender("CONFIDENTIALITY");
            } else if (gender == 1) {
                sysUser.setGender("MALE");
            } else if (gender == 2) {
                sysUser.setGender("FEMALE");
            }
        }
        if (user.containsKey("avatar")) {
            Map<String, String> avatar = (Map<String, String>) user.get("avatar");
            sysUser.setAvatar(avatar.get("avatar_origin"));
        }
        if (params.containsKey("is_employed")) {
            sysUser.setStatus("RESIGNATION");
        }
        if (user.containsKey("department_ids")) {
            List<String> departmentIds = (List<String>) user.get("department_ids");
            if (!departmentIds.isEmpty() && !departmentIds.get(0).equals("0")) {
                LambdaQueryWrapper<SysDept> deptQueryWrapper = new LambdaQueryWrapper<>();
                deptQueryWrapper.eq(SysDept::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                        .eq(SysDept::getOpenDeptId, departmentIds.get(0));
                SysDept sysDept = sysDeptMapper.selectOne(deptQueryWrapper);
                if (sysDept == null) {
                    log.error("部门不存在", params);
                    return false;
                }
                sysUser.setDeptId(sysDept.getId());
            }
        }
        sysUser.setCorporateId(Long.parseLong(params.get("corporate").toString()));
        return sysUserMapper.insert(sysUser) == 1;
    }

    @Override
    public boolean updateSysUser(Map<String, Object> params) {
        // 获取用户
        Map<String, Object> user = (Map<String, Object>) params.get("user");
        // 判断用户是否存在
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                .eq(SysUser::getOpenUserId, user.get("open_id").toString());
        SysUser sysUser = sysUserMapper.selectOne(queryWrapper);
        if (sysUser == null) {
            return false;
        }

        if (user.containsKey("name") && !user.get("name").equals("")) {
            sysUser.setUserName(user.get("name").toString());
        }
        if (user.containsKey("email") && !user.get("email").equals("")) {
            sysUser.setEmail(user.get("email").toString());
        }
        if (user.containsKey("mobile") && !user.get("mobile").equals("")) {
            sysUser.setMobile(user.get("mobile").toString().substring(3));
        }
        if (user.containsKey("gender")) {
            int gender = Integer.parseInt(user.get("gender").toString());
            if (gender == 0 || gender == 3) {
                sysUser.setGender( "CONFIDENTIALITY");
            } else if (gender == 1) {
                sysUser.setGender("MALE");
            } else if (gender == 2) {
                sysUser.setGender("FEMALE");
            }
        }
        if (user.containsKey("avatar")) {
            Map<String, String> avatar = (Map<String, String>) user.get("avatar");
            sysUser.setAvatar(avatar.get("avatar_origin"));
        }
        if (user.containsKey("department_ids")) {
            List<String> departmentIds = (List<String>) user.get("department_ids");
            if (!departmentIds.isEmpty() && !departmentIds.get(0).equals("0")) {
                LambdaQueryWrapper<SysDept> deptQueryWrapper = new LambdaQueryWrapper<>();
                deptQueryWrapper.eq(SysDept::getCorporateId, Long.parseLong(params.get("corporate").toString()))
                        .eq(SysDept::getOpenDeptId, departmentIds.get(0));
                SysDept sysDept = sysDeptMapper.selectOne(deptQueryWrapper);
                if (sysDept == null) {
                    log.error("部门不存在", params);
                    return false;
                }
                sysUser.setDeptId( sysDept.getId());
            }
        }
        if (user.containsKey("status")) {
            Map<String, Boolean> status = (Map<String, Boolean>) user.get("status");
            // 判断用户是否暂停，离职， 激活，退出，未加入 公司，是的则删除授权token
            if ((status.containsKey("is_frozen") && status.get("is_frozen").equals(true)) || (status.containsKey("is_resigned") && status.get("is_resigned").equals(true))
                    || (status.containsKey("is_active") && status.get("is_active").equals(false)) || (status.containsKey("is_exited") && status.get("is_exited").equals(true))
                    || (status.containsKey("is_unjoin") && status.get("is_unjoin").equals(true))) {
                if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TOKEN_KEY, sysUser.getCorporateId(), sysUser.getId()))){
                    redisUtils.delete(String.format(RedisKeyConstant.FEISHU_TOKEN_KEY, sysUser.getCorporateId(), sysUser.getId()));
                }
                if (redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC, sysUser.getCorporateId(), sysUser.getId()))){
                    redisUtils.delete(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC, sysUser.getCorporateId(), sysUser.getId()));
                }
                if (redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE, sysUser.getCorporateId(), sysUser.getId()))) {
                    redisUtils.delete(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE, sysUser.getCorporateId(), sysUser.getId()));
                }
            }
        }
        if (params.containsKey("is_employed")) {
            sysUser.setStatus("RESIGNATION");
        }
        return this.updateById(sysUser);
    }

    @Override
    public QuerySysUserRespVo findSysUserById(String id) {
        QueryWrapper<SysUser> query = new QueryWrapper<>();
        query.eq("t.id", id)
                .eq("t.deleted", 1);
        return sysUserMapper.findOne(query);
    }

    @Override
    public Page<QuerySysUserRespVo> findSysUserPage(Long corporateId, Integer pageIndex, Integer pageSize, String userName) {
        QueryWrapper<SysUser> query = new QueryWrapper<>();
        query.ne("t.id", "1")
                .eq("t.corporate_id", corporateId)
                .eq("t.deleted", 1)
                .eq(StringUtils.hasLength(userName), "t.user_name", userName);

        return (Page<QuerySysUserRespVo>) sysUserMapper.findPage(new Page<>(pageIndex, pageSize), query);
    }

    @Override
    public List<Map<String, Object>> findSelect(Long corporateId, String status) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(SysUser::getId, SysUser::getUserName)
                .eq(SysUser::getCorporateId, corporateId)
                .eq(org.apache.commons.lang3.StringUtils.isNotBlank(status), SysUser::getStatus, status)
                .ne(SysUser::getId, "1")
                .orderByDesc(SysUser::getCreateTime);
        return sysUserMapper.selectMaps(queryWrapper);
    }

    @Override
    public List<String> findUserIdsByDeptIds(List<String> deptIds) {
        List<String> ids = new ArrayList<>();
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(SysUser::getId)
                .in(SysUser::getDeptId, deptIds);
        List<Map<String, Object>> users = sysUserMapper.selectMaps(queryWrapper);
        for (Map<String, Object> user : users) {
            ids.add(user.get("id").toString());
        }
        return ids;
    }

    @Override
    public List<SysUser> queryByDeptId(String deptId) {
        return sysUserMapper.queryByDeptId(deptId);
    }

    @Override
    public List<String> queryByDeptIds(List<String> deptId) {
        return sysUserMapper.queryByDeptIds(deptId);
    }

    @Override
    public SysUser queryById(String id) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", id);
        return sysUserMapper.selectOne(queryWrapper);
    }
}

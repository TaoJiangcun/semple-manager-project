package com.semple.manager.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.report.bean.PerformanceUser;
import com.semple.manager.report.bean.SysUser;
import com.semple.manager.report.exception.ReportServiceException;
import com.semple.manager.report.mapper.PerformanceUserMapper;
import com.semple.manager.report.mapper.SysUserMapper;
import com.semple.manager.report.service.PerformanceUserService;
import com.semple.manager.report.vo.AddPerformanceUserReqVo;
import com.semple.manager.report.vo.BusinessUserReqVo;
import com.semple.manager.report.vo.resp.GetUserRespVo;
import com.semple.manager.report.vo.resp.PerformanceUserRespVo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PerformanceUserServiceImpl extends ServiceImpl<PerformanceUserMapper, PerformanceUser> implements PerformanceUserService {


    @Autowired(required = false)
    private HttpServletRequest request;


    @Autowired
    private SysUserMapper sysUserMapper;


    @Override
    public void add(AddPerformanceUserReqVo reqVo, Long corporateId) {
        if (CollectionUtils.isEmpty(reqVo.getUsers())) {
            throw new ReportServiceException(ExceptionEnum.PARAM_ERROR);
        }
        List<PerformanceUser> userList = new ArrayList<>();
        List<SysUser> sysUsers = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeleted, 1).in(SysUser::getId, reqVo.getUsers()));
        Map<String, String> userMap = CollectionUtils.isEmpty(sysUsers) ? Collections.EMPTY_MAP : sysUsers.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        for (String userId : reqVo.getUsers()) {
            if (this.baseMapper.selectOne(new LambdaQueryWrapper<PerformanceUser>().eq(PerformanceUser::getUserId, userId)
                    .eq(PerformanceUser::getDeleted, 1)) != null) {
                throw new ReportServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "员工" + userMap.get(userId) + "已加入统计名单，请移除后再保存");
            }
            PerformanceUser bussinessUser = new PerformanceUser();
            bussinessUser.setUserId(userId);
            bussinessUser.setUserName(userMap.get(userId));
            bussinessUser.setRole(reqVo.getRole());
            bussinessUser.setCorporateId(corporateId);
            bussinessUser.setCreateBy(request.getHeader("userId"));
            bussinessUser.setCreateTime(new Date());
            userList.add(bussinessUser);
        }
        if (!CollectionUtils.isEmpty(userList)) {
            this.baseMapper.insert(userList);
        }
    }

    @Override
    public Page<PerformanceUserRespVo> queryList(Integer pageNum, Integer pageSize, Long corporateId) {
        Page page = new Page(pageNum, pageSize);
        return this.baseMapper.queryList(page, corporateId);
    }

    @Override
    public Integer deleteById(Long id) {

        PerformanceUser performanceUser =  this.baseMapper.selectOne(new LambdaQueryWrapper<PerformanceUser>().eq(PerformanceUser::getId, id));
        return this.baseMapper.deleteById(id);
    }


    @Override
    public List<GetUserRespVo> queryAll(Long corporateId) {
        return this.baseMapper.queryAll(corporateId);
    }
}

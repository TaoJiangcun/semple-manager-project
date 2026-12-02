package com.semple.manager.hotmaterialderive.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.semple.manager.hotmaterialderive.bean.SysDept;
import com.semple.manager.hotmaterialderive.mapper.SysDeptMapper;
import com.semple.manager.hotmaterialderive.service.SysDeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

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

    @Override
    public List<SysDept> getNextlevelDept(String deptId) {
        return sysDeptMapper.getNextlevelDept(deptId);
    }
}

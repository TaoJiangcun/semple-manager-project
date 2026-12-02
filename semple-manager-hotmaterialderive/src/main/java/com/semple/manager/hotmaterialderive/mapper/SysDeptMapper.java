package com.semple.manager.hotmaterialderive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.hotmaterialderive.bean.SysDept;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface DepartmentInfoMapper
 * @date 2024/7/9
 * @description 部门信息mapper
 */
@Repository
public interface SysDeptMapper extends BaseMapper<SysDept> {




    /**
     * 根据部门id下级部门
     * @author aofaming
     * @date 2024/9/14 16:31
       * @param deptId
       * @return List<SysDept>
     */
    List<SysDept> getNextlevelDept(String deptId);
}

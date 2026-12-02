package com.semple.manager.report.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.report.bean.SysDept;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface DepartmentInfoService
 * @date 2024/7/9
 * @description 部门信息service
 */
public interface SysDeptService extends IService<SysDept> {





    List<SysDept> getNextlevelDept(String deptId);

}

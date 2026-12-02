package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.SysDept;
import org.apache.ibatis.annotations.Param;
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




    /**根据部门负责人查找**/
    SysDept queryByLeaderUserId (String leaderUserId);


    /**
     * 根据部门id下级部门
     * @author aofaming
     * @date 2024/9/14 16:31
       * @param deptId
       * @return List<SysDept>
     */
    List<SysDept> getNextlevelDept(String deptId);

    /**
     * 查询公司全部部门，包含已逻辑删除的数据，供全量同步恢复使用。
     */
    List<SysDept> selectAllByCorporateIdIncludeDeleted(@Param("corporateId") Long corporateId);

    /**
     * 全量同步更新部门，不受逻辑删除条件限制。
     */
    int updateForDirectorySync(SysDept sysDept);

    /**
     * 用户落库完成后补齐部门负责人。
     */
    int updateLeaderForDirectorySync(SysDept sysDept);
}

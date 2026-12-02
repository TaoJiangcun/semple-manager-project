package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.SysDept;
import com.semple.manager.base.vo.resp.QuerySysDeptRespVo;

import java.util.List;
import java.util.Map;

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

    boolean insertSysDept(Map<String,Object> body);

    boolean updateSysDept(Map<String,Object> body);

    Page<QuerySysDeptRespVo> findSysDeptPage(Long corporateId,Integer pageIndex, Integer pageSize, String deptName);

    /***
     * @author feilong
     * @description //获取部门下所有的部门
     * @date  2024/8/29 上午11:06
     * @param corporateId
     * @param deptId
     * @return * @return {@link List< String> }
     **/
    List<String> findSubDepartmentIds(Long corporateId,String deptId);


    /***
     * 根据部门负责人查询部门
     * @author aofaming
     * @date 2024/7/22 11:48
       * @param leaderUserId
       * @return SysDept
     */
    SysDept queryByLeaderUserId (String leaderUserId);



    List<SysDept> getNextlevelDept(String deptId);

}

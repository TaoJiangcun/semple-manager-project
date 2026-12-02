package com.semple.manager.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.report.bean.PerformanceUser;
import com.semple.manager.report.vo.resp.GetUserRespVo;
import com.semple.manager.report.vo.resp.PerformanceUserRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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
@Mapper
public interface PerformanceUserMapper extends BaseMapper<PerformanceUser> {



    void batchInsert(List<PerformanceUser> list);


    Page<PerformanceUserRespVo> queryList(Page page, @Param("corporateId") Long corporateId);



    List<GetUserRespVo> queryAll(@Param("corporateId") Long corporateId);
}

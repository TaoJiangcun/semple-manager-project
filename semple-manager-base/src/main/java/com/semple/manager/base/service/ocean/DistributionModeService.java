package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.DistributionMode;
import com.semple.manager.base.vo.req.AddDistributionModeReqVo;
import com.semple.manager.base.vo.resp.QueryDistributionModeRespVo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface DistributionModeService
 * @date 2024/7/24
 * @description 投放形式service
 */
public interface DistributionModeService extends IService<DistributionMode> {

    /**
     * @author feilong
     * @description //创建投放形式
     * @date  2024/7/24 下午2:58
     * @param distributionMode
     * @param createBy
     * @return * @return {@link boolean }
     **/
    boolean insert(AddDistributionModeReqVo distributionMode, String createBy);

    /**
     * @author feilong
     * @description //删除投放形式
     * @date  2024/7/24 下午2:59
     * @param id
     * @param updateBy
     * @return * @return {@link boolean }
     **/
    boolean deleteById(Long id, String updateBy);

    /***
     * @author feilong
     * @description //投放形式分页查询
     * @date  2024/7/26 下午4:07
     * @param pageIndex
     * @param pageSize
     * @param distributionModeName
     * @return * @return {@link Page<  QueryDistributionModeRespVo > }
     **/
    Page<QueryDistributionModeRespVo> findPage(Integer pageIndex, Integer pageSize, Long acctTypeId, String distributionModeName);

    List<QueryDistributionModeRespVo> findSelect(Long acctTypeId, String distributionModeName);

}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.OceanIndustryInfo;
import com.semple.manager.base.vo.req.AddOceanIndustryInfo;
import com.semple.manager.base.vo.resp.OceanIndustryInfoRespVo;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface OceanIndustryInfoService
 * @date 2024/7/24
 * @description 巨量行业信息
 */
public interface OceanIndustryInfoService extends IService<OceanIndustryInfo> {
    /**
     * @author feilong
     * @description //分页获取巨量行业信息
     * @date  2024/7/24 下午5:57
     * @param pageIndex
     * @param pageSize
     * @param firstIndustryId
     * @return * @return {@link Page< OceanIndustryInfoRespVo> }
     **/
    Page<OceanIndustryInfoRespVo> findPage(Integer pageIndex, Integer pageSize, Long firstIndustryId);

    List<Map<String, Object>> findAll(Long firstIndustryId);

    /***
     * @author feilong
     * @description //添加行业分类
     * @date  2024/7/29 下午3:16
     * @param oceanIndustryInfo
     * @return * @return {@link boolean }
     **/
    boolean insert(AddOceanIndustryInfo oceanIndustryInfo);

    void refreshOceanIndustryInfo();
}

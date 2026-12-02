package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.PlatformInfo;
import com.semple.manager.base.vo.req.QueryPlatformInfoReqVo;
import com.semple.manager.base.vo.resp.PlatformAgentCountRespVo;
import com.semple.manager.base.vo.resp.QueryPlatformInfoRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName PlafformInfoMapper
 * @Description 平台参数
 * @Author aofaming
 * @Date 2024/7/8 17:53
 * @Version 1.0
 */
@Repository
public interface PlatformInfoMapper extends BaseMapper<PlatformInfo> {



    /***
     * 查询列表
     * @author aofaming
     * @date 2024/7/8 18:23
       * @param page 
       * @return Page<PlatformInfo> 
     */

    Page<QueryPlatformInfoRespVo> queryList(Page<QueryPlatformInfoReqVo> page);
    
    
    
    /***
     * 
     * @author aofaming
     * @date 2024/7/8 18:27
       
       * @return List<PlatformInfo> 
     */
    List<PlatformInfo> queryAll();

    /**
     * 根据广告账户id 查询营销平台名称
     * @param advertiserId
     * @return
     */
    String queryNameByAdvertiserId(@Param("advertiserId") Long advertiserId);

    List<PlatformAgentCountRespVo> getPlatformAgentCount(@Param("corporateId") Long corporateId);
}

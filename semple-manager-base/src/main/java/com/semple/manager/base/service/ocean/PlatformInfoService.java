package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.PlatformInfo;
import com.semple.manager.base.vo.req.AddPlatformInfoReqVo;
import com.semple.manager.base.vo.req.QueryPlatformInfoReqVo;
import com.semple.manager.base.vo.resp.PlatformAgentCountRespVo;
import com.semple.manager.base.vo.resp.QueryPlatformInfoRespVo;

import java.util.List;
import java.util.Map;

/**
 * @ClassName PlatformInfoService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 18:00
 * @Version 1.0
 */
public interface PlatformInfoService {



    /***
     * 添加平台
     * @author aofaming
     * @date 2024/7/8 18:13
       * @param platformInfo 
       * @return Integer 
     */
    Integer add(AddPlatformInfoReqVo addReqVo);



    /***
     * 删除
     * @author aofaming
     * @date 2024/7/8 18:16
       * @param platformInfo
       * @return Integer
     */
    Integer delete(String id);



    /***
     * 查询分页
     * @author aofaming
     * @date 2024/7/8 18:16
       * @param reqVo
       * @return Page<PlatformInfo>
     */
    Page<QueryPlatformInfoRespVo> queryList(QueryPlatformInfoReqVo reqVo);
    Map<String,Object> queryAllByFeiShu();
    
    
    
    /***
     * 查询所有平台
     * @author aofaming
     * @date 2024/7/8 18:30
       
       * @return List<PlatformInfo> 
     */
    List<PlatformInfo> queryAll();




    /***
     * 通过营销平台name查询营销平台
     * @author aofaming
     * @date 2024/8/13 17:56
       * @param name
       * @return PlatformInfo
     */
    PlatformInfo  queryByName(String name);


    /***
     * 平台参数，根据平台分组统计代理商数量
     * @author aofaming
     * @date 2024/8/13 18:01
       * @return List<PlatformInfo>
     */
    List<PlatformAgentCountRespVo> getPlatformAgentCount(Long corporateId);


}

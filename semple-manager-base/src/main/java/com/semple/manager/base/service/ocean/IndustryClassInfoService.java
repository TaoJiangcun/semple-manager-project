package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.AddIndustryClassReqVo;
import com.semple.manager.base.vo.resp.QueryIndustryClassRespVo;

import java.util.List;

/**
 * @ClassName IndustryClassInfoService
 * @Description 行业分类信息service
 * @Author aofaming
 * @Date 2024/7/8 17:59
 * @Version 1.0
 */
public interface IndustryClassInfoService {



    /***
     * 添加平台
     * @author aofaming
     * @date 2024/7/8 18:13
     * @param addReqVo
     * @param createBy
     * @return Integer
     */
    boolean add(AddIndustryClassReqVo addReqVo, String createBy);



    /***
     * 删除
     * @author aofaming
     * @date 2024/7/8 18:16
     * @param userId
     * @param id
     * @return Integer
     */
    Integer delete(String userId, Long id);



    /***
     * 查询分页
     * @author aofaming
     * @date 2024/7/8 18:16
     * @param pageIndex
     * @param pageSize
     * @param acctTypeId
     * @param industryClassName
     * @param industryClassId
     * @return Page<PlatformInfo>
     */
    Page<QueryIndustryClassRespVo> findPage(Integer pageIndex, Integer pageSize,Long acctTypeRuleId, String industryClassName, Long industryClassId);


    List<QueryIndustryClassRespVo> findAll(Long acctTypeRuleId, String industryClassName, Long industryClassId);

}

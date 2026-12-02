package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.AddSystemTagInfoReqVo;
import com.semple.manager.base.vo.resp.QuerySystemTagRespVo;

import java.util.List;

/**
 * @ClassName SystemTagInfoService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 18:09
 * @Version 1.0
 */
public interface SystemTagInfoService {



    /***
     * 添加平台
     * @author aofaming
     * @date 2024/7/8 18:13
     * @param systemTagInfo
     * @return Integer
     */
    boolean add(AddSystemTagInfoReqVo systemTagInfo, String createBy);



    /***
     * 删除
     * @author aofaming
     * @date 2024/7/8 18:16
     * @param id
     * @return boolean
     */
    boolean delete(Long id);



    /***
     * @author feilong
     * @description //分页查询
     * @date  2024/7/30 上午11:42
     * @param pageIndex
     * @param pageSize
     * @param systemTagName
     * @return * @return {@link Page<QuerySystemTagRespVo> }
     **/
    Page<QuerySystemTagRespVo > findPage(Integer pageIndex, Integer pageSize, Long agentId, String systemTagName);

    List<QuerySystemTagRespVo > findAll(Long agentId, String systemTagName);

}

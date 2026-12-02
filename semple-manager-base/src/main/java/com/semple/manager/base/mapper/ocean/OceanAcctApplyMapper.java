package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.OceanAcctApply;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryOceanAcctApplyReqVo;
import com.semple.manager.base.vo.resp.GetOceanApplyRespVo;
import com.semple.manager.base.vo.resp.QueryOceanAcctApplyRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * @ClassName OceanAcctApplyMapper
 * @Description 巨量开户申请Mapper
 * @Author aofaming
 * @Date 2024/6/28 14:00
 * @Version 1.0
 */
@Repository
public interface OceanAcctApplyMapper extends BaseMapper<OceanAcctApply> {



    /***
     * 查询巨量
     * @author aofaming
     * @date 2024/7/1 14:14
       * @param page
 * @param oceanAcctApply
       * @return Page<QueryOceanAcctApplyRespVo>
     */
    @DataPermission(alias = "a",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryOceanAcctApplyRespVo> queryList(Page<QueryOceanAcctApplyReqVo> page,@Param("queryOceanAcctApplyReqVo") QueryOceanAcctApplyReqVo reqVo);






    /***
     * 根据id获取巨量开户申请
     * @author aofaming
     * @date 2024/7/5 16:28
       * @param id
       * @return GetOceanApplyRespVo
     */
    GetOceanApplyRespVo queryById(@Param("id") Long id);
}

package com.semple.manager.base.mapper.ocean;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.LittleredbookAcctApply;
import com.semple.manager.base.vo.req.QueryLittleRedBookAcctApplyReqVo;
import com.semple.manager.base.vo.resp.QueryLittleRedBookAcctApplyRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * @ClassName LittleRedBookAcctMapper
 * @Description 小红书开户申请mapper
 * @Author aofaming
 * @Date 2024/6/28 18:17
 * @Version 1.0
 */
@Repository
public interface LittleRedBookAcctMapper extends BaseMapper<LittleredbookAcctApply> {



    /***
     * 分页查询
     * @author aofaming
     * @date 2024/7/1 15:30
       * @param page 
 * @param littleRedbookAcctApply 
       * @return Page<QueryLittleRedBookAcctApplyRespVo> 
     */
    Page<QueryLittleRedBookAcctApplyRespVo> queryList(Page<QueryLittleRedBookAcctApplyReqVo> page,@Param("littleRedbookAcctApply") LittleredbookAcctApply littleRedbookAcctApply);
}

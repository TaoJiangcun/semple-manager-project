package com.semple.manager.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.AdvAcct;
import com.semple.manager.data.vo.req.QueryAcctListReqVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName AdvAcctMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/5 10:33
 * @Version 1.0
 */
@Repository
public interface AdvAcctMapper  extends BaseMapper<AdvAcct> {


    /***
     * 批量添加
     * @author aofaming
     * @date 2024/11/5 10:39
       * @param list 
       
     */
    void batchInsert(List<AdvAcct> list);




    Page<AdvAcct> queryList(Page<QueryAcctListReqVo> page, @Param("queryAcctListReqVo") QueryAcctListReqVo reqVo);




    List<String>  queryAll(@Param("acctType") String acctType,@Param("agentType") String agentType);


    void  deleteById(Long id);



    public int deleteByIds(Long[] ids);
}

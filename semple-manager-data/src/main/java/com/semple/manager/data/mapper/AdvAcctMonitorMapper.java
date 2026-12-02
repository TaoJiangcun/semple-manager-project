package com.semple.manager.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.AdvAcct;
import com.semple.manager.data.bean.AdvAcctMonitor;
import com.semple.manager.data.vo.req.QueryAcctListReqVo;
import com.semple.manager.data.vo.req.QueryMonitorAcctListReqVo;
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
public interface AdvAcctMonitorMapper extends BaseMapper<AdvAcctMonitor> {


    /***
     * 批量添加
     * @author aofaming
     * @date 2024/11/5 10:39
       * @param list 
       
     */
    void batchInsert(List<AdvAcctMonitor> list);




    Page<AdvAcctMonitor> queryList(Page<QueryMonitorAcctListReqVo> page, @Param("queryAcctListReqVo") QueryMonitorAcctListReqVo reqVo);




    List<AdvAcctMonitor>  queryAll(@Param("agentType") String agentType,@Param("platform") String platform);


    void  deleteById(Long id);



    public int deleteByIds(String[] ids);
}

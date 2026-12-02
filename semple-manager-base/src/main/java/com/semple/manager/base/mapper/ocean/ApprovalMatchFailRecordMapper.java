package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.ApprovalMatchFailRecord;
import com.semple.manager.base.vo.resp.QueryApprovalFaillListRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * @ClassName ApproveMatchFailRecordMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/6 10:49
 * @Version 1.0
 */
@Repository
public interface ApprovalMatchFailRecordMapper extends BaseMapper<ApprovalMatchFailRecord> {
    
    
    
    /***
     * 
     * @author aofaming
     * @date 2024/8/6 14:17
       * @param page 
 * @param approvalId
       * @return Page<QueryApproveFaillListRespVo> 
     */
    Page<QueryApprovalFaillListRespVo>  queryList(Page page, @Param("approvalId") Long approvalId);
}

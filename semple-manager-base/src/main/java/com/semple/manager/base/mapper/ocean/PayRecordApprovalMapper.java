package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.PayRecordApproval;
import com.semple.manager.base.vo.req.QueryPayRecordApproveListReqVo;
import com.semple.manager.base.vo.resp.QueryPayRecordApprovalListRespVo;
import org.springframework.stereotype.Repository;

/**
 * @ClassName PayRecordApproveMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/5 15:04
 * @Version 1.0
 */
@Repository
public interface PayRecordApprovalMapper extends BaseMapper<PayRecordApproval> {



    /***
     * 分页查询列表
     * @author aofaming
     * @date 2024/8/5 17:26
       * @param page
       * @return Page<QueryPayRecordApproveListRespVo>
     */
    Page<QueryPayRecordApprovalListRespVo> queryList(Page<QueryPayRecordApproveListReqVo> page);

}

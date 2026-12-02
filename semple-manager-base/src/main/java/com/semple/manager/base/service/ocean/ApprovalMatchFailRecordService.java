package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.ApprovalMatchFailRecord;
import com.semple.manager.base.vo.resp.QueryApprovalFaillListRespVo;

/**
 * @ClassName ApproveMatchFailRecordService
 * @Description 打款记录审核匹配失败记录service
 * @Author aofaming
 * @Date 2024/8/6 10:51
 * @Version 1.0
 */
public interface ApprovalMatchFailRecordService {




    /***
     * 添加审核匹配失败记录
     * @author aofaming
     * @date 2024/8/6 10:59
       * @param approvalMatchFailRecord
       * @return int
     */
    int add(ApprovalMatchFailRecord approvalMatchFailRecord);




    Page<QueryApprovalFaillListRespVo> queryList(Integer pageIndex, Integer pageSize, Long approveId);
}

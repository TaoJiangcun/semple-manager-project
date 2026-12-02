package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.ApprovalMatchFailRecord;
import com.semple.manager.base.mapper.ocean.ApprovalMatchFailRecordMapper;
import com.semple.manager.base.service.ocean.ApprovalMatchFailRecordService;
import com.semple.manager.base.vo.resp.QueryApprovalFaillListRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName ApproveMatchFailRecordServiceImpl
 * @Description 打款记录审批匹配失败记录
 * @Author aofaming
 * @Date 2024/8/6 10:51
 * @Version 1.0
 */
@Service
public class ApprovalMatchFailRecordServiceImpl implements ApprovalMatchFailRecordService {


    @Autowired
    private ApprovalMatchFailRecordMapper approvalMatchFailRecordMapper;

    @Override
    public int add(ApprovalMatchFailRecord approvalMatchFailRecord) {
        return approvalMatchFailRecordMapper.insert(approvalMatchFailRecord);
    }


    @Override
    public Page<QueryApprovalFaillListRespVo> queryList(Integer pageIndex, Integer pageSize, Long approveId) {
        Page page = new Page(pageIndex,pageSize);
        return approvalMatchFailRecordMapper.queryList(page,approveId);
    }
}

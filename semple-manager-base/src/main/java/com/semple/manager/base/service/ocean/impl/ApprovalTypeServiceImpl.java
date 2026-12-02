package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.ApprovalType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.ApprovalTypeMapper;
import com.semple.manager.base.service.ocean.ApprovalTypeService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.QueryApprovalTypeRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className ApprovalTypeServiceImpl
 * @date 2024/8/5
 * @description 审批类型实现类
 */
@Service
public class ApprovalTypeServiceImpl extends ServiceImpl<ApprovalTypeMapper, ApprovalType> implements ApprovalTypeService {
    @Autowired
    private ApprovalTypeMapper approvalTypeMapper;

    @Override
    public Boolean insert(ApprovalType approvalType) {
        // 判断审批类型名是否存在
        LambdaQueryWrapper<ApprovalType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalType::getApprovalTypeName, approvalType.getApprovalTypeName())
                .eq(ApprovalType::getPlatformId, approvalType.getPlatformId());
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "审批类型已存在");
        }
        return this.save(approvalType);
    }

    @Override
    public List<QueryApprovalTypeRespVo> findAll(String approvalTypeName,String platformId) {
        return approvalTypeMapper.findList(approvalTypeName, platformId);
    }
}

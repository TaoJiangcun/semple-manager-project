package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.ApprovalTemplate;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryApprovalTemplateRespVo;
import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.annotation.MapperScan;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface ApprovalTemplateMapper
 * @date 2024/8/5
 * @description 审批模版mapper
 */
@MapperScan
public interface ApprovalTemplateMapper extends BaseMapper<ApprovalTemplate> {

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    IPage<QueryApprovalTemplateRespVo> findPage(Page<ApprovalTemplate> page, @Param(Constants.WRAPPER) Wrapper<ApprovalTemplate> queryWrapper);
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryApprovalTemplateRespVo> findList(@Param(Constants.WRAPPER) Wrapper<ApprovalTemplate> wrapper);


    List<QueryApprovalTemplateRespVo> findInList(@Param(Constants.WRAPPER) Wrapper<ApprovalTemplate> wrapper);
}

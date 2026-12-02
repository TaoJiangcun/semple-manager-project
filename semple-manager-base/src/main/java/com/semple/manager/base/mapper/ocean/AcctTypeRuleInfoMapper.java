package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.AcctTypeRuleInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.AcctTypeRuleInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface AccTypeRuleInfoMapper
 * @date 2024/7/24
 * @description 账户分类规则信息
 */
public interface AcctTypeRuleInfoMapper extends BaseMapper<AcctTypeRuleInfo> {
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    AcctTypeRuleInfoRespVo findById(@Param("id") Long id);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    IPage<AcctTypeRuleInfoRespVo> finPage(Page<AcctTypeRuleInfoRespVo> page, @Param(Constants.WRAPPER) Wrapper<AcctTypeRuleInfo> wrapper);


    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<AcctTypeRuleInfoRespVo> findList(@Param(Constants.WRAPPER) Wrapper<AcctTypeRuleInfo> wrapper);
}

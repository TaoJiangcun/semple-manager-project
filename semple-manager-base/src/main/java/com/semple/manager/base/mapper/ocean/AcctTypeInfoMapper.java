package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.AcctTypeInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.base.vo.resp.QueryAcctTypeInfoPageRespVo;
import com.semple.manager.base.vo.resp.QueryAcctTypeInfoRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName AcctTypeInfoMapper
 * @Description 账户分类mapper
 * @Author aofaming
 * @Date 2024/7/8 17:58
 * @Version 1.0
 */
@Repository
public interface AcctTypeInfoMapper extends BaseMapper<AcctTypeInfo> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    IPage<QueryAcctTypeInfoPageRespVo> findPage(Page<QueryAcctTypeInfoPageRespVo> page, @Param(Constants.WRAPPER) Wrapper<AcctTypeInfo> wrapper);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryAcctTypeInfoRespVo> findList(@Param(Constants.WRAPPER) Wrapper<AcctTypeInfo> wrapper);

    /***
     * @author feilong
     * @description //获取账户分类规则不为空的账户分类
     * @date  2024/9/9 下午4:09
     * @param agentId
     * @param flag
     * @return * @return {@link List< QueryAcctTypeInfoRespVo> }
     **/
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryAcctTypeInfoRespVo> findAcctTypeRuleIdIsNotNull(@Param("agentId") Long agentId);

    /**
     * @author feilong
     * @description //获取投放形式不为空的账户分类
     * @date  2024/9/9 下午4:11
     * @param agentId
     * @return * @return {@link List< QueryAcctTypeInfoRespVo> }
     **/
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryAcctTypeInfoRespVo> findDistributionModeIsNotNull(@Param("agentId") Long agentId);

    List<AcctTypeInfo> queryByAgentIdAndAcctClassTypeId(@Param("agentId") Long agentId, @Param("acctClassTypeId") Long acctClassTypeId);


    /***
     * 通过id查询账户分类
     * @param ids
     * @return
     */
    List<AcctTypeInfoRespVo> queryByIds(List<Long> list);
}

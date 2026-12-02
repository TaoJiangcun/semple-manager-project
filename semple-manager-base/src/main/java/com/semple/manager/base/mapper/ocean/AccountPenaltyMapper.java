package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.AccountPenalty;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryAccountPenaltyRespVo;
import com.semple.manager.base.vo.resp.RedYellowPenaltyAccountOptionRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 账户扣罚记录的数据查询接口。
 */
public interface AccountPenaltyMapper extends BaseMapper<AccountPenalty> {
    /**
     * 按当前功能的数据权限分页查询账户扣罚记录。
     *
     * @param page           分页查询对象
     * @param corporateId    企业 ID
     * @param approvalStatus 审批状态
     * @param custId         所属客户 ID
     * @param advertiserName 广告账户 ID 或名称
     * @param id             原账户扣罚记录 ID
     * @return 扣罚记录及分页信息
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryAccountPenaltyRespVo> findPage(Page<?> page, @Param("corporateId") Long corporateId, @Param("approvalStatus")Integer approvalStatus,
                                             @Param("custId")String custId, @Param("advertiserName") String advertiserName,@Param("id") String id);

    /**
     * 查询新增红黄牌扣罚时可关联的记录，使用服务端解析的原列表负责人范围。
     *
     * @param page           分页查询对象
     * @param corporateId    企业 ID
     * @param keyword        原账户扣罚记录 ID 的搜索关键字
     * @param responsibleIds 允许访问的负责人 ID；null 表示本企业全部客户，空列表表示无权限
     * @return 原账户扣罚记录的可选项及分页信息
     */
    Page<RedYellowPenaltyAccountOptionRespVo> findRedYellowOptions(Page<?> page,
                                                                   @Param("corporateId") Long corporateId,
                                                                   @Param("keyword") String keyword,
                                                                   @Param("responsibleIds") List<String> responsibleIds);

    /**
     * 查询指定原扣罚记录的回填信息，同时校验企业及负责人范围。
     *
     * @param id             原账户扣罚记录 ID
     * @param corporateId    企业 ID
     * @param responsibleIds 允许访问的负责人 ID；null 表示本企业全部客户，空列表表示无权限
     * @return 有权访问的记录信息；不存在或无权限时返回 null
     */
    RedYellowPenaltyAccountOptionRespVo findRedYellowOption(@Param("id") Long id,
                                                          @Param("corporateId") Long corporateId,
                                                          @Param("responsibleIds") List<String> responsibleIds);
}

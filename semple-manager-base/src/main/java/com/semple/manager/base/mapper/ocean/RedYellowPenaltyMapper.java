package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.RedYellowPenalty;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.resp.QueryRedYellowPenaltyRespVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 红黄牌扣罚数据访问接口。
 *
 * @author  huyao
 * @date    2026/10/27
 */
public interface RedYellowPenaltyMapper extends BaseMapper<RedYellowPenalty> {

    /**
     * 按企业、审批状态和红黄牌类型分页查询数据权限范围内的扣罚记录。
     *
     * @param page        分页查询对象
     * @param corporateId 企业 ID
     * @param query       客户、账户、审批状态及牌类型等筛选条件
     * @return 红黄牌扣罚记录及分页信息
     */
    @DataPermission(alias = "ryp", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryRedYellowPenaltyRespVo> findPage(Page<?> page,
                                               @Param("corporateId") Long corporateId,
                                               @Param("query") QueryRedYellowPenaltyReqVo query);

    /**
     * 汇总账户扣罚记录关联的、已审批通过且未删除的红黄牌扣罚金额。
     *
     * @param accountPenaltyId 关联的账户扣罚记录 ID
     * @return 已通过的扣罚金额合计；无匹配记录时返回 0
     */
    BigDecimal sumApprovedAmountByAccountPenaltyId(@Param("accountPenaltyId") Long accountPenaltyId);

    /**
     * 锁定未删除的扣罚记录，串行处理审批状态变更。
     *
     * @param id 红黄牌扣罚记录 ID
     * @return 扣罚记录；不存在或已删除时返回 null
     */
    @Select("SELECT * FROM red_yellow_penalty WHERE id = #{id} AND deleted = 1 FOR UPDATE")
    RedYellowPenalty selectByIdForUpdate(@Param("id") Long id);
}

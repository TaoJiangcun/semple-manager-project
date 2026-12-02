package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RedYellowPenalty;
import com.semple.manager.base.vo.req.AddRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.req.QueryRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.req.UpdateRedYellowPenaltyApprovalStatusReqVo;
import com.semple.manager.base.vo.resp.QueryRedYellowPenaltyRespVo;
import com.semple.manager.base.vo.resp.RedYellowPenaltyAccountDetailRespVo;
import com.semple.manager.base.vo.resp.RedYellowPenaltyAccountOptionRespVo;

/**
 * 红黄牌扣罚业务接口，提供新增、审批及分页查询能力。
 *
 * @author  huyao
 * @date    2026/10/27
 */
public interface RedYellowPenaltyService extends IService<RedYellowPenalty> {

    /**
     * 新增扣罚记录，校验可用余额、冻结罚金并发送审批提醒。
     *
     * @param corporateId 企业 ID，用于读取飞书通知配置
     * @param userId      当前登录用户 ID
     * @param reqVo       红黄牌扣罚记录的新增参数
     * @return 添加及冻结处理完成时返回 true；校验失败时抛出异常
     */
    Boolean addRedYellowPenalty(Long corporateId, String userId, AddRedYellowPenaltyReqVo reqVo);

    /**
     * 审批红黄牌扣罚记录，通过时扣款，拒绝时解冻，并通知申请人。
     *
     * @param corporateId 企业 ID，用于读取飞书通知配置
     * @param reqVo       待审批记录、目标状态及操作人信息
     * @return 审批记录是否更新成功
     */
    Boolean updateApprovalStatus(Long corporateId, UpdateRedYellowPenaltyApprovalStatusReqVo reqVo);

    /**
     * 分页查询当前数据权限范围内的红黄牌扣罚记录。
     *
     * @param corporateId 企业 ID
     * @param query       客户、账户、关联记录及审批状态等筛选条件
     * @return 红黄牌扣罚记录及分页信息
     */
    Page<QueryRedYellowPenaltyRespVo> findPage(Long corporateId, QueryRedYellowPenaltyReqVo query);

    /**
     * 分页查询当前操作人在原账户扣罚列表中可访问的关联记录。
     *
     * @param corporateId 企业 ID
     * @param userId      当前操作人 ID
     * @param keyword     原账户扣罚记录 ID 的搜索关键字
     * @param pageIndex   页码
     * @param pageSize    每页记录数
     * @return 原账户扣罚记录的可选项及分页信息
     */
    Page<RedYellowPenaltyAccountOptionRespVo> findAccountPenaltyOptions(Long corporateId, String userId,
                                                                        String keyword, Integer pageIndex, Integer pageSize);

    /**
     * 读取有权关联的原扣罚记录及所属客户的可选资金账户。
     *
     * @param corporateId 企业 ID
     * @param userId      当前操作人 ID
     * @param id          原账户扣罚记录 ID
     * @return 表单回填信息及资金账户选项；无权限或不存在时抛出异常
     */
    RedYellowPenaltyAccountDetailRespVo getAccountPenaltyDetail(Long corporateId, String userId, Long id);
}

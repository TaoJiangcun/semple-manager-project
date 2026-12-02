package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AdvancesApproval;
import com.semple.manager.base.vo.req.AddAdvancesApprovalReqVo;
import com.semple.manager.base.vo.req.QueryAdvancesInfoPageReqVo;
import com.semple.manager.base.vo.req.UpdateAdvancesStatusReqVo;
import com.semple.manager.base.vo.resp.QueryAdvancesApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryAdvancesInfoDataDetailRespVo;
import com.semple.manager.base.vo.resp.QueryAdvancesInfoRespVo;
import com.semple.manager.base.vo.resp.QueryAdvancesInfoTitleSumRespVo;

import java.math.BigDecimal;

/**
 * @author longfei
 * @classname AdvancesApprovalService
 * @date 2024-10-12 14:33
 * @description 垫款审批 services
 */
public interface AdvancesApprovalService extends IService<AdvancesApproval> {
    /**
     * @param addAdvancesApprovalReqVo
     * @param corporateId
     * @param createBy
     * @author longfei
     * @date 2024-10-16 09:47:47
     * @description 提交垫款审批
     */
    Boolean submitApproval(AddAdvancesApprovalReqVo addAdvancesApprovalReqVo, Long corporateId, String createBy);

    /**
     * @param approvalCode
     * @param approvalStatus
     * @author longfei
     * @date 2024-10-16 09:48:16
     * @description 垫款审批回调更新垫款状态
     */
    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Boolean updateEffectiveStatusById(Long id);

    /**
     * @param id 记录id
     * @author longfei
     * @date 2024-10-16 09:57:13
     * @description 垫款定时任务检查
     */
    Boolean ScheduledTaskCheck(Long id);

    /**
     * @param updateAdvancesStatusReqVo 更新垫款参数
     * @author longfei
     * @date 2024-10-17 11:13:06
     */
    Boolean updateAdvancesStatusInvalid(UpdateAdvancesStatusReqVo updateAdvancesStatusReqVo, String createBy);

    /**
     * @param custId 客户id
     * @author longfei
     * @date 2024-10-17 14:09:07
     * @description 根据客户id查询生效中或已逾期的的垫款记录
     */
    QueryAdvancesApprovalRespVo getAdvancesApprovalByCustId(String custId);


    /**
     * @param approvalStatusCode 垫款审批状态
     * @param pageIndex
     * @param pageSize
     * @author longfei
     * @date 2024-10-17 14:13:11
     * @description 查询垫款审批列表
     */
    Page<QueryAdvancesApprovalRespVo> queryAdvancesApprovalPage(Long corporateId, String advanceCustId, String approvalStatusCode, Integer pageIndex,Integer pageSize);

    /**
     * @param advancesStatus 垫款生效状态
     * @param custId 客户id
     * @author longfei
     * @date 2024-10-28 13:24:42
     * @description 垫款管理列表接口
     */
    Page<QueryAdvancesInfoRespVo> queryAdvancesInfoPage(QueryAdvancesInfoPageReqVo param);


     /**
       * @param param
       * @return: QueryAdvancesInfoTitleRespVo
       * @author feilong
       * @date 2026-03-26 15:16:01
       * @description 垫款明细列表统计
       */
    QueryAdvancesInfoTitleSumRespVo queryAdvancesInfoTitle(QueryAdvancesInfoPageReqVo param);


     /**
       * @param param
       * @return: QueryAdvancesInfoDataDetailRespVo
       * @author feilong
       * @date 2026-03-26 15:17:14
       * @description 垫款明细->数据明细
       */
    Page<QueryAdvancesInfoDataDetailRespVo> queryAdvancesInfoDataDetailPage(QueryAdvancesInfoPageReqVo param);
    /**
     * @param reserveAcctId 备款账户id
     * @param tranAmount 交易金额
     * @param amount 需要增加或者减少的金额 正数时：回款（资金账户已用垫款减少）  负数时：垫款（资金账户已用垫款增加）
     * @param updateBy 更新人
     * @author longfei
     * @date 2024-10-28 13:32:47
     * @description 更新垫款已使用金额
     */
    boolean updateAdvancesUsedAmount(String reserveAcctId, BigDecimal amount, BigDecimal tranAmount, String updateBy);

    /**
     * @author longfei
     * @date 2024-10-28 13:35:48
     * @description 获取垫款已使用的总金额
     */
    BigDecimal getAdvancesUsedAmount();

}

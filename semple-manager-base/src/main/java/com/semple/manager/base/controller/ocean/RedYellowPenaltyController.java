package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportRedYellowPenaltyRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.RedYellowPenaltyExportServiceImpl;
import com.semple.manager.base.service.ocean.RedYellowPenaltyService;
import com.semple.manager.base.vo.req.AddRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.req.QueryRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.req.UpdateRedYellowPenaltyApprovalStatusReqVo;
import com.semple.manager.base.vo.resp.QueryRedYellowPenaltyRespVo;
import com.semple.manager.base.vo.resp.RedYellowPenaltyAccountDetailRespVo;
import com.semple.manager.base.vo.resp.RedYellowPenaltyAccountOptionRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 红黄牌扣罚接口，提供新增、分页查询及审批操作。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@RestController
@RequestMapping("/redYellowPenalty")
public class RedYellowPenaltyController {

    /**
     * 红黄牌扣罚业务服务。
     */
    @Autowired
    private RedYellowPenaltyService redYellowPenaltyService;

    /**
     * 红黄牌扣罚异步导出服务。
     */
    @Autowired
    private RedYellowPenaltyExportServiceImpl redYellowPenaltyExportService;

    /**
     * 新增红黄牌扣罚记录并冻结罚金，发送飞书群审批提醒。
     *
     * @param corporateId 企业 ID，用于读取飞书通知配置
     * @param userId      当前登录用户 ID
     * @param reqVo       红黄牌扣罚记录的新增参数
     * @return 新增处理结果
     */
    @PostMapping(value = "/add")
    @PreAuthorize(prems = "redYellowPenalty:add")
    public Result<Boolean> add(@RequestHeader Long corporateId, @RequestHeader String userId,
                               @Validated @RequestBody AddRedYellowPenaltyReqVo reqVo) {
        return Result.success(redYellowPenaltyService.addRedYellowPenalty(corporateId, userId, reqVo));
    }

    /**
     * 分页查询红黄牌扣罚记录。
     *
     * @param corporateId 企业 ID
     * @param query       客户、账户信息、关联记录及审批状态等查询条件
     * @return 当前数据权限范围内的扣罚记录及分页信息
     */
    @GetMapping(value = "/find/page")
    @PreAuthorize(prems = "redYellowPenalty:find:page")
    public Result<Page<QueryRedYellowPenaltyRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                              @Validated QueryRedYellowPenaltyReqVo query) {
        query.setCorporateId(corporateId);
        return Result.success(redYellowPenaltyService.findPage(corporateId, query));
    }

    /**
     * 创建红黄牌扣罚导出任务，筛选条件与列表查询一致。
     *
     * @param corporateId 企业 ID，覆盖请求体中的同名字段
     * @param userId      导出任务申请人 ID
     * @param query       待导出记录的筛选条件
     * @return 导出任务是否创建成功，文件在现有导出记录中下载
     */
    @PostMapping("/export/redYellowPenaltyRecord")
    @PreAuthorize(prems = "redYellowPenalty:export")
    public Result<Boolean> exportRedYellowPenaltyRecord(@RequestHeader Long corporateId, @RequestHeader String userId,
                                                        @Validated @RequestBody QueryRedYellowPenaltyReqVo query) {
        query.setCorporateId(corporateId);
        return Result.success(redYellowPenaltyExportService.executeExport(query, ExportTypeEnum.RED_YELLOW_PENALTY_LIST,
                userId, ExportRedYellowPenaltyRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }

    /**
     * 查询可关联的原账户扣罚记录，仅返回原列表数据权限范围内的记录。
     *
     * @param corporateId 企业 ID
     * @param userId      当前操作人 ID
     * @param keyword     原账户扣罚记录 ID 的搜索关键字
     * @param pageIndex   页码，默认 1
     * @param pageSize    每页记录数，默认 20
     * @return 关联记录选项及分页信息
     */
    @GetMapping("/accountPenalty/options")
    @PreAuthorize(prems = "redYellowPenalty:add")
    public Result<Page<RedYellowPenaltyAccountOptionRespVo>> findAccountPenaltyOptions(@RequestHeader Long corporateId,
                                                                                       @RequestHeader String userId,
                                                                                       @RequestParam(required = false) String keyword,
                                                                                       @RequestParam(defaultValue = "1") Integer pageIndex,
                                                                                       @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(redYellowPenaltyService.findAccountPenaltyOptions(corporateId, userId, keyword, pageIndex, pageSize));
    }

    /**
     * 回填选中扣罚记录的客户、负责人和广告账户，并返回该客户的资金账户选项。
     *
     * @param corporateId 企业 ID
     * @param userId      当前操作人 ID
     * @param id          原账户扣罚记录 ID
     * @return 新增表单回填信息及资金账户选项
     */
    @GetMapping("/accountPenalty/{id}")
    @PreAuthorize(prems = "redYellowPenalty:add")
    public Result<RedYellowPenaltyAccountDetailRespVo> getAccountPenaltyDetail(@RequestHeader Long corporateId,
                                                                               @RequestHeader String userId,
                                                                               @PathVariable Long id) {
        return Result.success(redYellowPenaltyService.getAccountPenaltyDetail(corporateId, userId, id));
    }

    /**
     * 审批红黄牌扣罚记录，按结果执行扣款或解冻，并通知申请人。
     *
     * @param corporateId 企业 ID，用于读取飞书通知配置
     * @param userId      当前登录用户 ID，作为审批操作人
     * @param reqVo       待审批记录及目标审批状态
     * @return 审批记录更新结果
     */
    @PostMapping(value = "/updateApprovalStatus")
    @PreAuthorize(prems = "redYellowPenalty:updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestHeader Long corporateId,
                                                @RequestHeader String userId,
                                                @Validated @RequestBody UpdateRedYellowPenaltyApprovalStatusReqVo reqVo) {
        reqVo.setUpdateUser(userId);
        return Result.success(redYellowPenaltyService.updateApprovalStatus(corporateId, reqVo));
    }
}

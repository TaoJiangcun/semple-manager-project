package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AccountPenalty;
import com.semple.manager.base.vo.req.AddAccountPenaltyReqVo;
import com.semple.manager.base.vo.req.UpdateAccountPenaltyApprovalStatusReqVo;
import com.semple.manager.base.vo.resp.QueryAccountPenaltyRespVo;

public interface AccountPenaltyService extends IService<AccountPenalty> {

    Boolean addAccountPenalty(Long corporateId, String userId,AddAccountPenaltyReqVo reqVo);

    Boolean updateApprovalStatus(Long corporateId,UpdateAccountPenaltyApprovalStatusReqVo reqVo);

    Page<QueryAccountPenaltyRespVo> findPage(Long corporateId, Integer approvalStatus, String custId, String advertiserName,String id, Integer pageIndex, Integer pageSize);

    void importAccountPenalty(String createUser, Long corporateId, String fileName);

}

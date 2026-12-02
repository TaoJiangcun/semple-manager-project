package com.semple.manager.base.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ContractAssociationApproval;
import com.semple.manager.base.vo.req.QueryContractAssociationApprovalReqVo;
import com.semple.manager.base.vo.req.SubmitContractAssociationApproval;
import com.semple.manager.base.vo.resp.QueryContractAssociationApprovalRespVo;

import java.util.List;

public interface ContractAssociationApprovalService extends IService<ContractAssociationApproval> {
    Boolean submitApproval(SubmitContractAssociationApproval submitContractAssociationApproval, String createBy);
    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Page<QueryContractAssociationApprovalRespVo> findPage(QueryContractAssociationApprovalReqVo queryContractAssociationApprovalReqVo);

     /**
       * @author feilong
       * @date 2026/2/10 18:13
       * @description 主体消耗其他合同列表使用
       */
    Page<QueryContractAssociationApprovalRespVo> findPageByAdvSubConsume(Long corporateId,String advertiserEntityName,String startDate, String endDate,Integer pageIndex,Integer pageSize);
    List<String> getCompanyPrincipal(Long corporateId);

}

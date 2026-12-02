package com.semple.manager.base.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ContractApproval;
import com.semple.manager.base.vo.req.ReuseContractReqVo;
import com.semple.manager.base.vo.resp.QueryContractApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryTotalRespVo;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月18日 11:24
 * @description
 */
public interface ContractApprovalService extends IService<ContractApproval> {

    void syncContractApprovalInfo(Long corporateId, String instanceCode, String approvalCode);

    List<String>  getCustPrincipalList(Long corporateId,Integer type);

    List<String> getCompanyPrincipal(Long corporateId,Integer type);

    List<String> getPlatformName(Long corporateId,Integer type);

     /**
       * @author feilong
       * @date 2025/11/20 10:52
      * @param corporateId
      * @return Integer  未归档预警天数
       * @description 合同未归档预警天数
       */
    Integer getArchiveWarningTime(Long corporateId);
    /**
       * @author feilong
       * @date 2025/11/20 10:52
      * @param corporateId
      * @param archiveWarningTime
      * @return boolean
       * @description 设置合同未归档预警天数
       */
    boolean setArchiveWarningTime(Long corporateId, Integer archiveWarningTime, String userId);

    /**
       * @author feilong
       * @date 2025/11/19 15:07
       * @description 合同审批列表
       */
    Page<QueryContractApprovalRespVo> findApprovalPage(Long corporateId,String approvalStatusCode, String platformId, String custId, String companyPrincipa, String custPrincipal, String applicantId, Integer pageIndex, Integer pageSize);
     /**
       * @author feilong
       * @date 2025/11/19 15:08
       * @description 合同列表
       */
    Page<QueryContractApprovalRespVo> findListPage(Long id,Long corporateId,Integer contractStatus, String platformId, String custId, String companyPrincipa, String custPrincipal, String applicantId, Integer pageIndex, Integer pageSize);

     /**
       * @author feilong
       * @date 2026/2/10 17:39
       * @description 主体消耗合同列表使用
       */
    Page<QueryContractApprovalRespVo> findPageByAdvSubConsume(Long corporateId, String custPrincipal, String startDate, String endDate,Integer pageIndex, Integer pageSize);

    QueryTotalRespVo findByCustId(String custId);

    Page<QueryContractApprovalRespVo> findByCustIdPage(Long corporateId, String custId, String custPrincipal, List<Integer> contractStatus,Integer pageIndex, Integer pageSize);

    List<QueryContractApprovalRespVo> findBycompanyPrincipalAndCustPrincipal(Long corporateId,String companyPrincipal, String custPrincipal);


    boolean endContract(Long id, String userId);

    boolean reuseContract(ReuseContractReqVo reqVo, String userId);

    void checkTask();
}

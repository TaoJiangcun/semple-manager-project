package com.semple.manager.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ContractApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryContractApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryTotalRespVo;
import com.semple.manager.base.vo.resp.ocean.ContractCountRespVo;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ContractApprovalMapper extends BaseMapper<ContractApproval> {
    /**
     * @param type 1.审批列表使用 2.合同列表使用 3.客户关联合同列表使用
     * @return null
     * @author feilong
     * @date 2025/11/21 17:00
     * @description
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryContractApprovalRespVo> findPage(Page<?> page, @Param("type") Integer type, @Param("corporateId") Long corporateId,
                                               @Param("id") Long id,
                                               @Param("approvalStatusCode") String approvalStatusCode,
                                               @Param("contractStatus") Integer contractStatus,
                                               @Param("platformName") String platformName, @Param("custId") String custId,
                                               @Param("companyPrincipal") String companyPrincipa, @Param("custPrincipal") String custPrincipal,
                                               @Param("applicantId") String applicantId);

    Page<QueryContractApprovalRespVo> findPageByAdvSubConsume(Page<?> page, @Param("corporateId") Long corporateId, @Param("custPrincipal") String custPrincipal,@Param("startDate") String startDate,@Param("endDate") String endDate);

    Page<QueryContractApprovalRespVo> findByCustIdPage(Page<?> page, @Param("corporateId") Long corporateId, @Param("custId") String custId,
                                                       @Param("custPrincipal") String custPrincipal, @Param("contractStatusList")List<Integer> contractStatusList);


    List<ContractApproval> findArchiveContractAlert(@Param("corporateId") Long corporateId, @Param("days") Integer days);

    List<ContractApproval> findContractExpiration(@Param("corporateId") Long corporateId);

    boolean updateContractPendIngEffectiveToInEffective(@Param("corporateId") Long corporateId);

    boolean updateContractInEffectiveToExpirted(@Param("corporateId") Long corporateId);

    List<QueryTotalRespVo> findByCustIds(@Param("custIds") List<String> custId);

    List<QueryContractApprovalRespVo> findBycompanyPrincipalAndCustPrincipal(@Param("corporateId") Long corporateId, @Param("companyPrincipal") String companyPrincipal, @Param("custPrincipal") String custPrincipal);


    List<String> findCustPrincipalList(@Param("corporateId") Long corporateId, @Param("type") Integer type);

    List<String> findCompanyPrincipal(@Param("corporateId") Long corporateId, @Param("type") Integer type);

    List<String> getPlatformName(@Param("corporateId") Long corporateId, @Param("type") Integer type);


    List<ContractCountRespVo> getSubjectContractCount(@Param("corporateId") Long corporateId);
}

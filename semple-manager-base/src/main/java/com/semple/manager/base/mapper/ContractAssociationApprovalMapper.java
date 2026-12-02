package com.semple.manager.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ContractAssociationApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryContractAssociationApprovalRespVo;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ContractAssociationApprovalMapper extends BaseMapper<ContractAssociationApproval> {

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryContractAssociationApprovalRespVo> findPage(Page<QueryContractAssociationApprovalRespVo> page,
                                                          @Param("corporateId")Long corporateId,
                                                          @Param("approvalStatusCode")String approvalStatusCode,
                                                          @Param("contractStatus") Integer contractStatus,
                                                          @Param("contractType") Integer contractType,
                                                          @Param("companyPrincipal") String companyPrincipal,
                                                          @Param("advertiserEntityName") String advertiserEntityName,
                                                          @Param("associatedEntity") String associatedEntity);

    Page<QueryContractAssociationApprovalRespVo> findPageByAdvSubConsume(Page<QueryContractAssociationApprovalRespVo> page,@Param("corporateId")Long corporateId,
                                                                         @Param("advertiserEntityName") String advertiserEntityName,
                                                                         @Param("startDate") String startDate, @Param("endDate") String endDate);

    @DataPermission(filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<String> getCompanyPrincipal(@Param("corporateId") Long corporateId);


    @MapKey("companyName")
    List<Map<String,Object>> getSubjectContractCount(@Param("corporateId") Long corporateId, @Param("companyNames") List<String> companyNames);
}

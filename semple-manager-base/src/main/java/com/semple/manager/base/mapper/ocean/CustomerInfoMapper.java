package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.vo.ExportCustomerInfoVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.CustomerInfoRespVo;
import com.semple.manager.base.vo.resp.GetCustByGroupIdRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerInfoSelectRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerTypeGroupCountRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsCustPaySettingRespVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;


/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface CustomerInfo
 * @date 2024/6/28
 * @description 客户信息mapper
 */
@Repository
public interface CustomerInfoMapper extends BaseMapper<CustomerInfo> {

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "id")
    List<QueryCustomerTypeGroupCountRespVo> findGroupByCustomerTypeCounts(@Param("ew") Wrapper<CustomerInfo> queryWrapper);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS, filter = "id")
    CustomerInfoRespVo findCustomerInfoById(@Param("ew")Wrapper<CustomerInfo> queryWrapper, @Param("id") String id);

    CustomerInfoRespVo findInternalCustomerInfoById(@Param("id") String id);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "id")
    List<QueryCustomerInfoSelectRespVo> findCustomerInfoSelect(@Param("corporateId") Long corporateId, @Param("platformId") String platformId, @Param("tag") String tag);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS, filter = "id")
    List<QueryCustomerInfoSelectRespVo> findCustomerInfoSelect1(@Param("corporateId")Long corporateId, @Param("platformId") String platformId, @Param("tag") String tag);

    List<QueryCustomerInfoSelectRespVo> findCustInfoForXP(@Param("ew")Wrapper<CustomerInfo> queryWrapper, @Param("platformId") String platformId);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS, filter = "id")
    IPage<CustomerInfoRespVo> findCustomerInfoPage(IPage<CustomerInfo> page, @Param("ew") Wrapper<CustomerInfo> queryWrapper);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "id")
    IPage<ExportCustomerInfoVo> exportCustomerInfo(IPage<CustomerInfo> page,@Param("ew") Wrapper<CustomerInfo> queryWrapper);

    int delCustomerInfo(@Param("id") String id);

     /**
       * @author feilong
       * @date 2025/2/19 17:21
      * @param custId  客户id
      * @return Long 公司Id
       * @description 获取客户所属公司id
       */
     Long findCustomerCorporateId(@Param("custId") String custId);

    /**
     * @param queryWrapper
     * @author longfei
     * @date 2024-09-27 10:00:11
     * @description 内部调用获取列表
     */
    List<CustomerInfo> findInternalCustomerInfoList(@Param("ew") Wrapper<CustomerInfo> queryWrapper);

    /***
     * 根据收款账户，收款账号，代理商 查询客户
     * @author aofaming
     * @date 2024/8/8 10:15
       * @param paramMap
       * @return List<CustomerInfo>
     */
    List<CustomerInfo> queryCust(Map<String,Object> paramMap);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS,filter = "id")
    Page<CustomerInfo> queryCustByPage(Page<CustomerInfo> page,@Param("corporateId")Long corporateId, @Param("custId") String custId);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS,filter = "id")
    List<String> queryCustIdByList(@Param("corporateId")Long corporateId, @Param("custId") String custId);


    /***
     * 通过群获取客户
     * @author aofaming
     * @date 2024/8/22 16:12
       * @param groupId
 * @param messagePlatformCode
       * @return GetCustByGroupIdRespVo
     */
    GetCustByGroupIdRespVo queryCustByGroupId(@Param("groupId") String groupId,@Param("messagePlatformCode") String messagePlatformCode );


    int updateByCustId(CustomerInfo entity);


    int queryCountByUserId( Map<String, Object> queryCountCustMap);

    /**
     * 小红书支付配置列表
     * @param corporateId
     * @return
     */
    @DataPermission(alias = "xcps",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<XhsCustPaySettingRespVo> findXhsPayUserList(Page<?> page,@Param("corporateId") Long corporateId);
}

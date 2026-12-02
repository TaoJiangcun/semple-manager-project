package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.vo.ExportCustomerInfoVo;
import com.semple.manager.base.vo.req.AddCustomerInfoReqVo;
import com.semple.manager.base.vo.req.BatchUpdateCustomerInfoReqVo;
import com.semple.manager.base.vo.req.FeishuSelectReqVo;
import com.semple.manager.base.vo.req.QueryCustomerInfoPageReqVo;
import com.semple.manager.base.vo.resp.CustomerInfoRespVo;
import com.semple.manager.base.vo.resp.GetCustByGroupIdRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerInfoSelectRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerTypeGroupCountRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsCustPaySettingRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface CustomerInfoService
 * @date 2024/6/28
 * @description 客户信息
 */
public interface CustomerInfoService extends IService<CustomerInfo> {

    /**
     * @author feilong
     * @description //添加客户信息
     * @date  2024/7/1 下午7:30
     * @param addCustomerInfoReqVo
     * @return * @return {@link Result< CustomerInfoRespVo> }
     **/
    boolean insertCustomerInfo(Long corporateId, String createBy,AddCustomerInfoReqVo addCustomerInfoReqVo);

    /**
     * @author feilong
     * @description //修改客户信息
     * @date  2024/7/1 下午7:30
     * @param id
     * @param addCustomerInfoReqVo
     * @return * @return {@link Result< String> }
     **/
    boolean updateCustomerInfo(Long corporateId, String updateBy,String id, AddCustomerInfoReqVo addCustomerInfoReqVo);

    CustomerInfoRespVo findOneById(String id);


    /***
     * @author feilong
     * @description // 安装账户分类统计客户数量
     * @date  2024/8/12 下午3:08
     * @param custName
     * @param custTypeCode
     * @param paymentTypeCode
     * @param mediumId
     * @param corporateId
     * @param startTime
     * @param endTime
     * @return * @return {@link List< QueryCustomerTypeGroupCountRespVo> }
     **/

    List<QueryCustomerTypeGroupCountRespVo> findCustTypeGroupCount(QueryCustomerInfoPageReqVo reqVo);

    /**
     * @author feilong
     * @description //条件查询所有参数
     * @date  2024/7/10 上午10:43
     * @param custName  客户名称
     * @param custTypeCode  客户类型code
     * @param paymentTypeCode 打款类型Id
     * @param mediumId  媒介id
     * @param agentId  代理商id
     * @param startTime  开始时间
     * @param endTime  结束时间
     * @param pageIndex  分页索引
     * @param pageSize  分页大小
     * @return * @return {@link Page<CustomerInfoRespVo> }
     **/
    Page<CustomerInfoRespVo> findAll(QueryCustomerInfoPageReqVo reqVo);

    int delCustomerInfo(String id);

    /**
     * @param 公司id
     * @param 客户名称
     * @author longfei
     * @date 2024-11-12 17:12:23
     * @description 导出客户信息
     * @return java.lang.String 下载地址
     */
    //String exportCustomerInfo(Long corporateId, String custTypeCode, String custName);

    /**
     * 导出分页
     * @return
     */
    Page<ExportCustomerInfoVo> findExportPage(QueryCustomerInfoPageReqVo param);


    /**
     * @param dataPreType 数据权限区分, 1.按负责人 2.负责人或商务
     * @author longfei
     * @date 2024-11-22 14:54:31
     */
    List<QueryCustomerInfoSelectRespVo> findSelect(Long corporateId, String platformId, Integer dataPreType, String tag);


    /***
     * 通过群id 获取群绑定的客户信息
     * @author aofaming
     * @date 2024/8/22 16:12
     * @param groupId
     * @param messagePlatformCode
     * @return GetCustByGroupIdRespVo
     */
    GetCustByGroupIdRespVo queryCustByGroupId(String groupId,String messagePlatformCode);

    List<QueryCustomerInfoSelectRespVo> findCustInfoForXP(Long corporateId, String platformId);

    /**
     * 导入客户信息
     * @param userId
     * @param corporateId
     * @param fileUrl
     */
    void importExcel(String userId, Long corporateId, String fileUrl);
    /**
     * 删除校验，判断是否有关联的资金账户、广告账户
     * @return
     */
    Integer removeVerification(String custId);

    /**
     * 批量编辑
     * @param reqVo
     * @return
     */
    Boolean batchUpdateInfo(@RequestBody BatchUpdateCustomerInfoReqVo reqVo);

    Map<String, Object> getCustInfoByCorporateId(Long corporateId, FeishuSelectReqVo feishuSelectReqVo);

    /**
     * 配置小红书支付设置用户
     * @param custIds
     * @return
     */
    Boolean buildXhsPayUser(List<String> custIds, String userId);

    /**
     * 小红书支付配置列表
     * @param corporateId
     * @return
     */
    Page<XhsCustPaySettingRespVo> findXhsPayUserList(Long corporateId, Integer pageIndex, Integer pageSize);
}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AdvertiserAcctInfo;
import com.semple.manager.base.bean.vo.ImportAdvertiserAcctRecordVo;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @ClassName AdvertiserAcctInfoService
 * @Description 广告账户service
 * @Author aofaming
 * @Date 2024/6/28 16:52
 * @Version 1.0
 */
public interface AdvertiserAcctInfoService extends IService<AdvertiserAcctInfo> {

    /**
     * 新增账号账号主体前置校验
     *
     * @param corporateId
     * @param platformId
     * @param advertiserSubject
     * @return
     */
    Boolean checkAdverSub(Long corporateId,String platformId,String advertiserSubject,Long advertiserId);

    /****
     * 新增广告账户
     * @author aofaming
     * @date 2024/6/28 17:00
       * @param AddAdvAcctReqVo
       * @return int
     */
    int  addAdvAcct(AddAdvAcctReqVo advReqVo, Long corporateId);


    /**
     * 查询所有广告账户
     * @author aofaming
     * @date 2024/6/28 17:37
     * @return List<QueryAllAdvAcctVo>
     */
    List<QueryAllAdvAcctReqVo> queryAllAdv(String platformId, Long agentId, String custId);

     /**
       * @author feilong
       * @date 2025/2/5 10:13
       * @param custName 客户名称
       * @param advertiserName 广告账户名称
       * @return Page<QueryAdvAcctRespVo>
      * @description 账户查询功能
       */
    Page<QueryAdvAcctRespVo> acctQuery(Long corporateId, String custName,String advertiserName,String advertiserSubject,Integer pageIndex,Integer pageSize);


    /***
     * 分页查询广告账户列表
     * @author aofaming
     * @date 2024/7/2 16:20
       * @param reqVo 
       * @return Page<QueryAdvAcctRespVo> 
     */
    Page<QueryAdvAcctRespVo> queryList(QueryAdvAcctReqVo reqVo);

    /**
     * 批量编辑时，查询广告账户列表
     * @param corporateId
     * @param reqVo
     * @return
     */
    Page<QueryAdvAcctRespVo> queryAdvList(Long corporateId, QueryBatchAdvAcctReqVo reqVo);

    /**
     * 导出账户信息
     * @param reqVo
     * @return
     */
    String exportAdvAcct(QueryAdvAcctReqVo reqVo);
    
    int delAdvertiserAcctInfo(Long id);
    
    
    /***
     * 根据id更新广告账户
     * @author aofaming
     * @date 2024/7/2 17:37
       * @param id 
       * @return Integer 
     */
    Integer updateById(UpdateAdvAcctInfoReqVo reqVo,String userId);


    Boolean batchUpdateAdvAcct(Long corporateId,String userId,UpdateBatchAdvAcctInfoReqVo reqVo);




    /***
     * 分页查询开户申请对应的广告账户
     * @author aofaming
     * @date 2024/8/16 15:15
       * @param pageIndex
 * @param pageSize
 * @param id
       * @return Page<GetAdvAcctRespVo>
     */
    Page<GetAdvAcctRespVo> queryApplyAdv(Long pageIndex, Long pageSize, Long id);






    /***
     * 获取广告账户信息
     * @author aofaming
     * @date 2024/8/16 16:01
       * @param advertiserId 
 * @param agentId 
 * @param acctTypeId 
       * @return GetAdvInfoRespVo 
     */
    GetAdvInfoRespVo getAdvInfo(Long advertiserId,Long agentId,Long acctTypeId);




    /***
     * 账户禁用
     * @author aofaming
     * @date 2024/8/16 18:49
     * @param id
     * @return int
     */
    int updateAcctDisable(Long id);


    /***
     * 账户启动
     * @author aofaming
     * @date 2024/8/16 18:49
     * @param id
     * @return int
     */
    int updateAcctEnable(Long id);
    
    
    
    /***
     * 批量保存广告账户
     * @author aofaming
     * @date 2024/8/17 14:49
       * @param list 
       
     */
    void  saveAdvAcct(List<AdvertiserAcctInfo> list);




    /***
     * 查询广告账户是否存在
     * @author aofaming
     * @date 2024/8/17 14:54
       * @param ids
       * @return int
     */
    int queryAdvCount(List<Long> ids,Long corporateId);





    /***
     * 通过广告账户id 获取广告账户信息
     * @author aofaming
     * @date 2024/8/22 17:55
       * @param advertiserId
       * @return GetAdvertiserInfoRespVo
     */
    Map<String,GetAdvertiserInfoRespVo> queryByAdvId(List<Long> advertiserIds,Long corporateId, int tranType);



    AdvertiserInfoRespVo getByAdvId(Long advertiserId,Long corporateId);

    void importExcel(String createUser, Long corporateId, String fileName, Integer agentType);



    void doImportExcel(List<ImportAdvertiserAcctRecordVo> importAdvertiserAcctRecordVos, String createUser, Long corporateId, String fileName, Integer agentType);

    String uploadImportExcel(MultipartFile multipartFile);



    List<AdvAcctRespVo> queryAdvAcct(Long acctTypeId,Long systemTagId, Long agentId,String filterParam,String custId);



    List<AdvAcctRespVo> queryCustAcct(Long acctTypeId,Long systemTagId, Long agentId,String filterParam,String custId);

    // 全量同步
    void syncOceanAdvertiserStatus();

    /**
     * 广告账户详情（带返点）
     * @param advertiserId
     * @return
     */
    QueryAdvAcctRespVo queryById(Long advertiserId, Long corporateId);

     /**
       * @author feilong
       * @description 更行所有广告账户巨量行业信息
       */
    void updateAdvIndustryClassInfo();





    /**
       * @author aofaming
       * @description 更新广告账户所属代理商
       */
    void updateAgent(AdvAcctUpdateAgentReqVo reqVo,Long corporateId);


    /***
     * 批量更新广告账户所属代理商
     * @param reqVo
     * @param corporateId
     */
    void batchUpdateAgent(BatchUpdateAdvAgentReqVo reqVo,Long corporateId);




    /***
     * 查询当前登录者广告账户
     * @param reqVo
     * @param corporateId
     * @return
     */
    List<QueryAllAdvAcctReqVo> queryAdvByCustResponsId(String userId,Long acctTypeId,String advertiserId);
    java.util.List<String> findExistingAccountIds(java.util.List<String> advertiserIds, Long corporateId);
}

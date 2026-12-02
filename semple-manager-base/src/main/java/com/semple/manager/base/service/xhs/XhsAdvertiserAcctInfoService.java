package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.base.bean.xhs.vo.ImportXhsAdvertiserAcctRecordVo;
import com.semple.manager.base.vo.req.xhs.AddXhsAdvertiserAcctInfo;
import com.semple.manager.base.vo.req.xhs.XhsAdvertiserAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsAdvertiserAcctInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsBrandUserIdRespVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface XhsAdvertiserAcctInfoService extends IService<XhsAdvertiserAcctInfo> {

     /**
       * @author feilong
       * @date 2025/3/19 10:29
       * @param addXhsAdvertiserAcctInfo
       * @return Boolean
       * @description 新增广告账户信息
       */
    Boolean addXhsAdvertiserAcctInfo(String userId, AddXhsAdvertiserAcctInfo addXhsAdvertiserAcctInfo);

     /**
       * @author feilong
       * @date 2025/3/19 11:10
       * @param custId  客户id
       * @param subAdvertiserName 子账户名称或者子账户ID或者投放账号ID
       * @return QueryXhsAdvertiserAcctInfoRespVo
       * @description
       */
    Page<QueryXhsAdvertiserAcctInfoRespVo> findPage(XhsAdvertiserAcctInfoPageReqVo param);

     /**
       * @author feilong
       * @date 2025/3/19 11:45
       * @param id
       * @return Boolean
       * @description 根据记录id删除广告账户
       */
    Boolean deletedById(String id,String userId);


    /**
     * @Param id
     * @Param status
     * @Return java.lang.Boolean
     * @Author feilong
     * @Date 2026/4/15 16:05
     * @Description 修改广告账户状态
     */
    Boolean updateStatus(String id,Integer status, String userId);

     /**
       * @author feilong
       * @date 2025/3/19 14:52
       * @param xhsAdvertiserAcctInfo
       * @return Boolean
       * @description 更新广告账户信息
       */
    Boolean updateXhsAdvertiserAcctInfo(String userId,XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo);

     /**
       * @author feilong
       * @date 2025/3/19 18:37
      * @param createUser
      * @param corporateId
      * @param fileName
       * @description
       */
    void importExcel(String createUser,Long corporateId, String fileName);



    void doImportExcel(List<ImportXhsAdvertiserAcctRecordVo> importAdvertiserAcctRecordVos,String createUser, Long corporateId, String fileName);

     /**
       * @author feilong
       * @date 2025/3/19 18:37
      * @param multipartFile
      * @return String 文件名称
       * @description
       */
    String uploadImportExcel(MultipartFile multipartFile);

    QueryXhsAdvertiserAcctInfoRespVo findBySubAdvertiserId(String subAdvertiserId);

    /**
     * 通过投放账户id 获取广告账户信息
     * @param campaignAccountIds
     * @return
     */
    Map<String, GetXhsAdvertiserInfoRespVo> queryByCampaignAccountId(List<String> campaignAccountIds);


    /**
     * 通过子账户id 获取广告账户信息
     * @param subAdvertiserIds
     * @return
     */
    Map<String, GetXhsAdvertiserInfoRespVo> queryBySubAdvertiserId(List<String> subAdvertiserIds);

    /**
     * 根据子账户id获取广告账户信息
     * @param subAdvertiserId
     * @return
     */
    GetXhsAdvertiserInfoRespVo getByAdvId(String subAdvertiserId);

    /**
     * 广告账户下拉框列表
     * @param custId
     * @param agentId
     * @return
     */
    List<QueryXhsAdvertiserAcctInfoRespVo> querySelectList(String custId, Long agentId);

    /**
     * 获取小红书广告主信息
     * @return
     */
    List<XhsBrandUserIdRespVo> queryXhsBrandUserInfo();

}

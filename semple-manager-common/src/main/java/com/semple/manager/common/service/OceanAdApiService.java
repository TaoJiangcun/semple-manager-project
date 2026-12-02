package com.semple.manager.common.service;

import com.semple.manager.common.entity.AccountInfoBean;
import com.semple.manager.common.entity.QueryTransferBalance;
import com.semple.manager.out.vo.req.*;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.out.vo.resp.OceanBatchRechargeRespVo;
import com.semple.manager.out.vo.resp.QueryAdvAcctInfoRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.Result;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanAdApiService
 * @Description 巨量广告api Service 接口
 * @Author aofaming
 * @Date 2023/12/4 14:15
 * @Version 1.0
 */
public interface OceanAdApiService {






    /***
     *  获取accessToken
     * @author aofaming
     * @date 2023/12/4 16:51
       * @param uid
     * @param auth_code

     */
    Result getAccessToken(String state, String auth_code);


    /***
     * 判断用户是否授权
     * @author aofaming
     * @date 2023/12/5 10:02
       * @param userId
       * @return Result<Boolean>
     */
    Boolean isAuth(String userId, String agentType);






//    /***
//     * 代理商转账
//     * @author aofaming
//     * @date 2023/12/5 10:59
//       * @param reqVo
//
//     */
//    String recharge(OceanAdRechargeReqVo reqVo);
//
//
//
//    /***
//     * 代理商退款
//     * @author aofaming
//     * @date 2023/12/19 17:36
//       * @param reqVo
//       * @return String
//     */
//    String refund(OceanAdRefundReqVo reqVo);
//
//
//
//    /***
//     * 批量广告主账户转账
//     * @author aofaming
//     * @date 2023/12/13 16:53
//       * @param list
//       * @return List<String>
//     */
//    List<OceanBatchRechargeRespVo> batchRecharge(OceanBatchRechargeReqVo reqVo);

    /***
     * 批量刷新 用户access_token
     * @author aofaming
     * @date 2023/12/6 13:36
       
       
     */
    void batchRefreshToken();



    /***
     * 刷新用户access_token
     * @author aofaming
     * @date 2023/12/6 15:01
       * @param key

     */
    void refreshToken(String key,int retry);




    /***
     * 上传素材视频到ad
     * @author aofaming
     * @date 2024/2/23 10:27
     * @param reqVo
     * @return VideoUploadRespVo
     */
    Map<String,Object> videoUpload(BatchVideoUploadReqVo reqVo);



    /***
     * 上传素材图片到ad
     * @author aofaming
     * @date 2024/2/23 10:30
     * @param reqVo
     * @return ImgUploadRespVo
     */
    Map<String,Object> imgUpload(BatchImgUploadReqVo reqVo);



    /***
     * 批量删除视频素材
     * @author aofaming
     * @date 2024/2/28 14:33
     * @param reqVo
     * @return String[]
     */
    String[] deleteVideo(DeleteVideoReqVo reqVo);


    /***
     * 批量删除图片素材
     * @author aofaming
     * @date 2024/2/28 14:53
     * @param reqVo
     * @return String[]
     */
    String[] deleteImage(DeleteImgReqVo reqVo);




    /***
     * 获取广告账户余额
     * @author aofaming
     * @date 2024/4/7 10:46
     * @param accessToken
     * @param advertiserId
     * @return BigDecimal
     */
    BigDecimal getAccountBalance(String agentType,String userId,Long advertiserId);

    /***
     * 查询广告账户信息
     * @author aofaming
     * @date 2024/4/17 18:27
     * @param accessToken
     * @param accountIds
     * @return List<AccountInfoBean>
     */
    List<QueryAdvAcctInfoRespVo> queryAccountInfo(String accessToken, List<Long> accountIds);



    /***
     * 查询广告账户信息
     * @author aofaming
     * @date 2024/4/17 18:27
     * @param accessToken
     * @param advertiserId
     * @return List<AccountInfoBean>
     */
    GetAdvAcctInfoRespVo getAccountInfo(String accessToken, Long advertiserId);



    List<GetAdvAcctInfoRespVo> getAccountInfo(String accessToken, List<Long> advertiserId, Long corporateId, String openUserId,
                                              String groupName, String custName, TransferTypeEnum typeEnum, int retry);


    GetAdvAcctInfoRespVo getAccountInfo(String agentType, String userId, Long advertiserId);


    QueryTransferBalance queryTransferBalance(String agentType, String accessToken, Long advertiserId);


    @Deprecated
    String generateScreenshot(Long agentId, Long advertierId, String agentName, String advertiserName, String transactionSeq, String amount, String transationType);
}

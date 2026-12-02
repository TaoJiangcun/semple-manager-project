package com.semple.manager.common.service;

import com.semple.manager.common.entity.AccountInfoBean;
import com.semple.manager.common.entity.QueryTransferBalance;
import com.semple.manager.out.vo.req.*;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.out.vo.resp.IndustryRespVo;
import com.semple.manager.out.vo.resp.OceanBatchRechargeRespVo;
import com.semple.manager.utils.util.Result;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanQianchuanService
 * @Description 巨量千川接口service
 * @Author aofaming
 * @Date 2023/12/6 10:27
 * @Version 1.0
 */
public interface OceanQianchuanService {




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



    /***
     * 批量刷新 access_token
     * @author aofaming
     * @date 2023/12/6 13:36


     */
    void batchRefreshToken();


    /***
     * 刷新用户access_token
     * @author aofaming
     * @date 2023/12/6 15:07
       * @param key

     */
    void refreshToken(String key,int retry);


//    /****
//     * 代理商转账
//     * @author aofaming
//     * @date 2023/12/6 14:01
//       * @param reqVo
//       * @return String
//     */
//    String recharge(OceanQianchuanRechargeReqVo reqVo);
//
//
//    /***
//     * 代理商退款
//     * @author aofaming
//     * @date 2023/12/19 17:49
//       * @param reqVo
//       * @return String
//     */
//    String refund(OceanQianchuanRefundReqVo reqVo);
//
//    /***
//     *
//     * @author aofaming
//     * @date 2023/12/13 17:20
//     * @param reqVo
//     * @return List<Result<String>>
//     */
//    List<OceanBatchRechargeRespVo> batchRecharge(OceanBatchRechargeReqVo reqVo);





    /***
     * 获取行业列表
     * @author aofaming
     * @date 2024/1/16 14:47
       * @param level
       * @return List<IndustryRespVo>
     */
    List<IndustryRespVo> getIndustryList(Integer level, String userId, String agentType);





    /***
     * 上传素材视频到千川
     * @author aofaming
     * @date 2024/2/23 10:27
       * @param reqVo
       * @return VideoUploadRespVo
     */
    Map<String,Object> videoUpload(BatchVideoUploadReqVo reqVo);



    /***
     * 上传素材图片到千川
     * @author aofaming
     * @date 2024/2/23 10:30
       * @param reqVo
       * @return ImgUploadRespVo
     */
    Map<String,Object>  imgUpload(BatchImgUploadReqVo reqVo);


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
     * 获取广告账户或者代理商余额
     * @author aofaming
     * @date 2024/4/7 10:18
     * @param accessToken
     * @param advertiserId
     * @return BigDecimal
     */
    BigDecimal getAccountBalance(String agentType,String userId, Long advertiserId);

    /***
     * 获取广告账户或者代理商余额
     * @author aofaming
     * @date 2024/4/7 10:18
     * @param accessToken
     * @param advertiserId
     * @return BigDecimal
     */
    QueryTransferBalance queryTransferBalance(Long agentId, String accessToken, Long advertiserId);





    GetAdvAcctInfoRespVo getAccountInfo(String agentType, String userId, Long advertiserId);
    /***
     * 查询广告账户信息
     * @author aofaming
     * @date 2024/4/17 18:19
     * @param accessToken
     * @param advertiserId
     * @return List<AccountInfoBean>
     */
    GetAdvAcctInfoRespVo getAccountInfo(String accessToken, Long advertiserId);
}

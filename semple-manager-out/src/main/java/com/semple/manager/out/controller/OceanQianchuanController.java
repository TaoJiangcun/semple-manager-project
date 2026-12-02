package com.semple.manager.out.controller;

import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanQianchuanService;
import com.semple.manager.out.constants.OutBaseConstant;
import com.semple.manager.out.service.impl.OceanQianchuanJobServiceImpl;
import com.semple.manager.out.vo.req.BatchImgUploadReqVo;
import com.semple.manager.out.vo.req.BatchVideoUploadReqVo;
import com.semple.manager.out.vo.req.DeleteImgReqVo;
import com.semple.manager.out.vo.req.DeleteVideoReqVo;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.out.vo.resp.IndustryRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanQianchuanController
 * @Description 巨量千川接口
 * @Author aofaming
 * @Date 2023/12/6 9:52
 * @Version 1.0
 */
@RestController
@RequestMapping("/oceanqianchuan/")
@Slf4j
public class OceanQianchuanController {


    @Autowired
    private OceanQianchuanService oceanQianchuanServiceImpl;


    /***
     * 巨量千川回调
     * @author aofaming
     * @date 2023/12/14 15:51
       * @param state
     * @param auth_code
       * @return Result
     */
    @GetMapping("callback.do")
    public ModelAndView callback(@RequestParam("state") String state, @RequestParam("auth_code") String auth_code) {
        Result result= oceanQianchuanServiceImpl.getAccessToken(state,auth_code);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("auth");
        return modelAndView;
    }


    /***
     * 判断用户是否授权
     * @author aofaming
     * @date 2023/12/5 10:05
     * @param userId
     * @return Result<Boolean>
     */
    @GetMapping("isAuth.do")
    public Result<Boolean>  isAuth(String userId,String agentType){
        return Result.success(oceanQianchuanServiceImpl.isAuth(userId,agentType));
    }

    /***
     * 代理商转账
     * @author aofaming
     * @date 2023/12/6 15:01
     * @param reqVo
     * @return Result<String>
     */
//    @ApiOperation("代理商转账")
//    @PostMapping("recharge.do")
//    public Result<String> recharge(@RequestBody @Valid OceanQianchuanRechargeReqVo reqVo){
//        return Result.success(oceanQianchuanServiceImpl.recharge(reqVo));
//    }

    /***
     * 代理商退款
     * @author aofaming
     * @date 2023/12/6 15:01
     * @param reqVo
     * @return Result<String>
     */
//    @ApiOperation("代理商退款")
//    @PostMapping("refund.do")
//    public Result<String> refund(@RequestBody @Valid OceanQianchuanRefundReqVo reqVo){
//        return Result.success(oceanQianchuanServiceImpl.refund(reqVo));
//    }

    /***
     * 刷新用户access_token
     * @author aofaming
     * @date 2023/12/6 15:05
     * @param userId
     * @return Result
     */
    @GetMapping("refreshToken.do")
    public Result refreshToken(String userId,String agentType){
        if (agentType.equals(OutBaseConstant.AGENT_TYPE_SEMPLE)) {
            oceanQianchuanServiceImpl.refreshToken(OutBaseConstant.OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY.concat(userId),1);
        } else if (agentType.equals(OutBaseConstant.AGENT_TYPE_YOUJIAZE)) {
            oceanQianchuanServiceImpl.refreshToken(OutBaseConstant.OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY.concat(userId),1);
        }else{
            throw new OutServiceException(ExceptionEnum.PARAM_ERROR);
        }
        return Result.success();
    }

    /***
     * 代理商批量转账
     * @author aofaming
     * @date 2023/12/13 18:01
       * @param reqVo 
       * @return Result<List<Result<String>>> 
     */
//    @ApiOperation("代理商批量转账")
//    @PostMapping("batchRecharge.do")
//    public Result<List<OceanBatchRechargeRespVo>> batchRecharge(@RequestBody @Valid OceanBatchRechargeReqVo reqVo){
//        return Result.success(oceanQianchuanServiceImpl.batchRecharge(reqVo));
//    }


    @GetMapping("getIndustryList.do")
    public Result<List<IndustryRespVo>>  getIndustryList( Integer level,String userId, String agentType){
        return Result.success(null);
    }


    /***
     * 上传素材视频到千川
     * @author aofaming
     * @date 2024/2/23 10:15
       * @param reqVo 
       * @return Result 
     */
    @PostMapping("videoUpload.do")
    public Result<Map<String,Object>>  videoUpload(@RequestBody @Valid BatchVideoUploadReqVo reqVo){
        return Result.success(oceanQianchuanServiceImpl.videoUpload(reqVo));
    }

    /***
     * 上传素材图片到千川
     * @author aofaming
     * @date 2024/2/23 10:19
       * @param reqVo 
       * @return Result 
     */
    @PostMapping("imgUpload.do")
    public Result<Map<String,Object>>  imgUpload(@RequestBody @Valid BatchImgUploadReqVo reqVo){
        return Result.success(oceanQianchuanServiceImpl.imgUpload(reqVo));
    }


    /***
     * 千川批量删除图片素材
     * @author aofaming
     * @date 2024/2/28 15:09
       * @param reqVo 
       * @return Result<String[]> 
     */
    @PostMapping("deleteImg.do")
    public Result<String[]> deleteImage(@RequestBody @Valid DeleteImgReqVo reqVo){
        return Result.success(oceanQianchuanServiceImpl.deleteImage(reqVo));
    }

    /***
     * 千川批量删除视频素材
     * @author aofaming
     * @date 2024/2/28 15:09
       * @param reqVo 
       * @return Result<String[]> 
     */
    @PostMapping("deleteVideo.do")
    public Result<String[]> deleteVideo(@RequestBody @Valid DeleteVideoReqVo reqVo){
        return Result.success(oceanQianchuanServiceImpl.deleteVideo(reqVo));
    }




    /***
     * 获取广告主账户信息
     * @author aofaming
     * @date 2024/8/24 13:49
     * @param accessToken
     * @param advertiserId
     * @return Result<GetAdvAcctInfoRespVo>
     */
    @GetMapping("getAccountInfo")
    public Result<GetAdvAcctInfoRespVo> getAccountInfo(@RequestParam("accessToken") String accessToken, @RequestParam("advertiserId") Long advertiserId){
        return Result.success(oceanQianchuanServiceImpl.getAccountInfo(accessToken,advertiserId));
    }
}

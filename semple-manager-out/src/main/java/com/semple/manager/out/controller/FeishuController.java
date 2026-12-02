//package com.semple.manager.out.controller;
//
//import com.semple.manager.common.entity.Parameter;
//import com.semple.manager.common.service.FeishuService;
//import com.semple.manager.out.vo.req.SendWxMessageVo;
//import com.semple.manager.utils.util.Result;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.servlet.ModelAndView;
//
//
///**
// * @ClassName: FeishuController
// * @Description:
// * @Author: qinjing
// * @Date:2024/5/13 11:30
// * @Version: 1.0
// */
//@Api(tags = "文件处理接口")
//@RestController
//@RequestMapping("/feishu/")
//@Slf4j
//public class FeishuController {
//
//    @Autowired
//    FeishuService feishuService;
//
//    @ApiOperation("发送飞书卡片消息")
//    @PostMapping("sendMessage.do")
//    public Result<Boolean> sendMessage(@RequestBody Parameter parameter){
//
//        return Result.success(feishuService.createMessage(parameter.getIphone(), parameter.getHeadline(), parameter.getContent(), parameter.getColorText(),parameter.getButtonText(), parameter.getButtonLink()));
//    }
//
//
//    @ApiOperation("发送企业微信消息")
//    @PostMapping("sendWxMessage.do")
//    public Result<Boolean> sendWxMessage(@RequestBody SendWxMessageVo reqVo){
//        return Result.success(feishuService.sendWxMsg(reqVo.getTextContent(),reqVo.getConversationId(),"",reqVo.getType(),null));
//    }
//
//
//
//    @ApiOperation("发送企业微信充值消息")
//    @GetMapping("sendRechargeMsg.do")
//    public ModelAndView sendRechargeMsg(String key){
//        Result result =feishuService.sendRechargeMsg(key);
//        ModelAndView modelAndView = new ModelAndView();
//        modelAndView.addObject("result",result);
//        modelAndView.setViewName("result");
//         return modelAndView;
//    }
//
//
//    @ApiOperation("发送企业微信退款消息")
//    @GetMapping("sendRefundMsg.do")
//    public ModelAndView sendRefundMsg(String key){
//        Result result = feishuService.sendRefundMsg(key);
//        ModelAndView modelAndView = new ModelAndView();
//        modelAndView.addObject("result",result);
//        modelAndView.setViewName("result");
//        return modelAndView;
//    }
//
//
//    @ApiOperation("发送企业微信退现金消息")
//    @GetMapping("sendCashMsg.do")
//    public ModelAndView  sendCashMsg(String key){
//        Result result = feishuService.sendCashMsg(key);
//        ModelAndView modelAndView = new ModelAndView();
//        modelAndView.addObject("result",result);
//        modelAndView.setViewName("result");
//        return modelAndView;
//    }
//
//
//    @ApiOperation("发送企业微信转账消息")
//    @GetMapping("sendTransferMsg.do")
//    public ModelAndView  sendTransferMsg(String key){
//        Result result = feishuService.sendTransferMsg(key);
//        ModelAndView modelAndView = new ModelAndView();
//        modelAndView.addObject("result",result);
//        modelAndView.setViewName("result");
//        return modelAndView;
//    }
//}

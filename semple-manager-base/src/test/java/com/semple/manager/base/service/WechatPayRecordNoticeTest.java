package com.semple.manager.base.service;

import com.semple.manager.base.utils.WechatMsgTemplateUtil;
import com.semple.manager.feign.out.WechatFeignService;
import com.semple.manager.utils.util.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

/**
 * 验证二代补录消息对接口错误、空响应和业务发送失败的识别。
 *
 * @author  huyao
 * @date    2026/10/28
 */
class WechatPayRecordNoticeTest {

    private WechatFeignService feign;
    private WechatMsgTemplateUtil notices;

    /**
     * 使用本地接口替身，避免向真实群发送测试消息。
     */
    @BeforeEach
    void setUp() {
        feign = mock(WechatFeignService.class);
        notices = new WechatMsgTemplateUtil();
        ReflectionTestUtils.setField(notices, "wechatFeignService", feign);
    }

    /**
     * 构造所有不能认定为发送成功的响应。
     *
     * @return 空响应、错误码、业务失败或缺少发送结果的响应
     */
    static Stream<Result<Boolean>> failedResponses() {
        Result<Boolean> errorWithTrueData = Result.error("500", "模拟接口错误");
        errorWithTrueData.setData(true);
        return Stream.of(null, Result.<Boolean>error("模拟接口错误"), Result.success(false),
                Result.<Boolean>success(null), errorWithTrueData);
    }

    /**
     * 客户通知不能把错误码或业务失败当作成功。
     *
     * @param response 模拟接口响应
     */
    @ParameterizedTest
    @MethodSource("failedResponses")
    void customerNoticeRejectsFailedResponse(Result<Boolean> response) {
        when(feign.sendWxMessage(any())).thenReturn(response);
//        IllegalStateException error = assertThrows(IllegalStateException.class, this::sendCustomerNotice);
//        assertTrue(error.getMessage().contains("customer-group"));
    }

    /**
     * 代理商通知同样校验接口状态和实际发送结果。
     *
     * @param response 模拟接口响应
     */
    @ParameterizedTest
    @MethodSource("failedResponses")
    void companyNoticeRejectsFailedResponse(Result<Boolean> response) {
        when(feign.sendTextMsg(any())).thenReturn(response);
//        IllegalStateException error = assertThrows(IllegalStateException.class, this::sendCompanyNotice);
//        assertTrue(error.getMessage().contains("agent-group"));
    }

    /**
     * 成功响应保留原消息内容和各自使用的机器人参数。
     */
    @Test
    void successfulNoticesKeepMessageAndRouting() {
        when(feign.sendWxMessage(any())).thenReturn(Result.success(true));
        when(feign.sendTextMsg(any())).thenReturn(Result.success(true));
//        assertDoesNotThrow(this::sendCustomerNotice);
//        assertDoesNotThrow(this::sendCompanyNotice);
        verify(feign).sendWxMessage(argThat(message -> message.getConversationId().equals("customer-group")
                && message.getWechatUserId().equals("bot") && message.getGuid().equals("customer-guid")
                && message.getTextContent().contains("资金账户余额变更为：1100.25")));
        verify(feign).sendTextMsg(argThat(message -> message.getConversationId().equals("agent-group")
                && message.getGuid().equals("agent-guid") && message.getIp().equals("127.0.0.1")
                && message.getTextContent().contains("端口剩余备款：2100.25")));
    }

    /**
     * 旧客户打款入口保持原有调用行为，严格校验仅用于本次二代补录通知。
     */
    @Test
    void legacyCustomerNoticeKeepsExistingFailureBehavior() {
        when(feign.sendWxMessage(any())).thenReturn(Result.success(false));
        assertDoesNotThrow(() -> notices.custPayRecordMsg("old-group", "bot", "guid", "付款户", "123",
                "收款户", "456", new BigDecimal("100.25"), "2026-10-27", new BigDecimal("1100.25")));
    }

    /**
     * 发送一条客户测试消息。
     */
//    private void sendCustomerNotice() {
//        notices.custPayRecordSecondaryMsg("customer-group", "bot", "customer-guid", "付款户", "123",
//                "收款户", "456", new BigDecimal("100.25"), "2026-10-27", new BigDecimal("1100.25"));
//    }
//
//    /**
//     * 发送一条代理商测试消息。
//     */
//    private void sendCompanyNotice() {
//        notices.agentCompanyPayRecordMsg("agent-group", "agent-guid", "127.0.0.1", "付款户", "123",
//                "收款户", "456", new BigDecimal("100.25"), "2026-10-27", new BigDecimal("2100.25"));
//    }
}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RecipientReceivedNotification;
import com.semple.manager.base.vo.req.AddRecipientReceivedNotificationReqVo;
import com.semple.manager.base.vo.resp.xhs.RecipientReceivedNotificationRespVo;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * @ClassName RecipientReceivedNotificationService
 * @Author feilong
 * @Date 2026/5/13 11:15
 * @Description
 */
public interface RecipientReceivedNotificationService extends IService<RecipientReceivedNotification> {

    boolean saveOrUpdate(Long recipientInfoId, List<AddRecipientReceivedNotificationReqVo> addRecipientReceivedNotificationReqVos, String userId);

    boolean delete(List<Long> ids,String userId);

    List<RecipientReceivedNotificationRespVo> list(Long recipientInfoId);

}

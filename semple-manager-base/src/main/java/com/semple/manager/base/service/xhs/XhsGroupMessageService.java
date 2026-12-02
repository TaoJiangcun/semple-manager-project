package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsGroupMessage;
import com.semple.manager.base.vo.req.xhs.SaveXhsGroupMessageReqVo;
import com.semple.manager.base.vo.req.xhs.UpdateXhsGroupMessageReqVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo;

/**
 * @ClassName XhsGroupMessageService
 * @Author feilong
 * @Date 2026/3/30 17:19
 * @Description 小红书群消息服务
 */
public interface XhsGroupMessageService extends IService<XhsGroupMessage> {
    /**
     * @Param reqVo
     * @Return boolean
     * @Author feilong
     * @Date 2026/3/31 13:43
     * @Description 保存或者小红书群消息
     */
    boolean saveXhsGroupMessage(Long corporateId,String userId,SaveXhsGroupMessageReqVo reqVo);

    /**
     * @Param reqVo
     * @Return boolean
     * @Author feilong
     * @Date 2026/3/31 13:43
     * @Description 修改小红书群消息
     */
    boolean updateXhsGroupMessage(Long corporateId,String userId, UpdateXhsGroupMessageReqVo reqVo);

    boolean deletedById(String userId, Long id);

    /**
     * @Param corporateId
     * @Return java.util.List<com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo>
     * @Author feilong
     * @Date 2026/3/31 14:32
     * @Description 查询小红书群消息列表
     */
    Page<QueryXhsGroupMessageRespVo> queryXhsGroupMessagePage(Long corporateId, Integer pageIndex, Integer pageSize);

    /**
     * @Param corporateId
     * @Param id
     * @Return com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo
     * @Author feilong
     * @Date 2026/5/11 18:25
     * @Description 查看详情
     */
    QueryXhsGroupMessageRespVo queryXhsGroupMessageById(Long corporateId, Long  id);

    /**
     * @Param corporateId
     * @Param groupMessageType
     * @Return com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo
     * @Author feilong
     * @Date 2026/3/31 17:23
     * @Description 获取小红书群消息
     */
    QueryXhsGroupMessageRespVo queryXhsGroupMessage(Long corporateId, Integer groupMessageType, String passphrase);
}

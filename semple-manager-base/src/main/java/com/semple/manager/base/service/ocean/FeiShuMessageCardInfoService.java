package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.FeishuMessageCardInfo;
import com.semple.manager.base.vo.req.FeiShuMessageCardInfoReqVo;
import com.semple.manager.base.vo.resp.QueryFeiShuMessageCardInfoRespVo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface FeiShuMessageCardInfoService
 * @date 2024/9/18
 * @description 飞书消息卡信息service
 */
public interface FeiShuMessageCardInfoService extends IService<FeishuMessageCardInfo> {

    Boolean insert(Long corporateId, List<FeiShuMessageCardInfoReqVo> feiShuMessageCardInfoList, String createBy);

    List<QueryFeiShuMessageCardInfoRespVo> findAll(Long corporateId);

    QueryFeiShuMessageCardInfoRespVo findInternalOne(Long corporateId, Long messageCardTypeId);
}

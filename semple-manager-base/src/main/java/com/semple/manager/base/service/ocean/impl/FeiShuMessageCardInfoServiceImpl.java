package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.FeishuMessageCardInfo;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.FeiShuMessageCardInfoMapper;
import com.semple.manager.base.service.ocean.FeiShuMessageCardInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.FeiShuMessageCardInfoReqVo;
import com.semple.manager.base.vo.resp.QueryFeiShuMessageCardInfoRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import java.util.*;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuMessageCardInfoServiceImpl
 * @date 2024/9/18
 * @description 飞书消息service实现类
 */
@Service
public class FeiShuMessageCardInfoServiceImpl extends ServiceImpl<FeiShuMessageCardInfoMapper,FeishuMessageCardInfo> implements FeiShuMessageCardInfoService {

    @Autowired
    private FeiShuMessageCardInfoMapper feiShuMessageCardInfoMapper;

    @Override
    public Boolean insert(Long corporateId, List<FeiShuMessageCardInfoReqVo> feiShuMessageCardInfoList, String createBy) {
        if (CollectionUtils.isEmpty(feiShuMessageCardInfoList)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(),"参数不可为空");
        }
        List<String> cardIds = new ArrayList<>();
        feiShuMessageCardInfoList.forEach(i->{
            if (cardIds.contains(i.getTemplateId())){
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(),"卡片id不可重复");
            }
            cardIds.add(i.getTemplateId());
        });
        for (FeiShuMessageCardInfoReqVo feiShuMessageCardInfo : feiShuMessageCardInfoList) {
           LambdaQueryWrapper<FeishuMessageCardInfo> queryWrapper = new LambdaQueryWrapper<>();
           queryWrapper.eq(FeishuMessageCardInfo::getCorporateId, corporateId)
                   .eq(FeishuMessageCardInfo::getFeishuMessageCardTypeId, feiShuMessageCardInfo.getMessageCardTypeId())
                   .eq(FeishuMessageCardInfo::getDeleted, 1);
            FeishuMessageCardInfo feishuMessageCardInfoHistory = feiShuMessageCardInfoMapper.selectOne(queryWrapper);
            if (feishuMessageCardInfoHistory != null) {
               // 当消息类型已存在时走更新逻辑
                feishuMessageCardInfoHistory.setUpdateBy(createBy);
                feishuMessageCardInfoHistory.setTemplateId(feiShuMessageCardInfo.getTemplateId());
                feishuMessageCardInfoHistory.setUpdateTime(new Date());
                feiShuMessageCardInfoMapper.updateById(feishuMessageCardInfoHistory);
           } else {
               // 当不存在时走新增逻辑
               FeishuMessageCardInfo feishuMessageCardInfoEntity = new FeishuMessageCardInfo();
               feishuMessageCardInfoEntity.setCorporateId(corporateId);
               feishuMessageCardInfoEntity.setFeishuMessageCardTypeId(feiShuMessageCardInfo.getMessageCardTypeId());
               feishuMessageCardInfoEntity.setTemplateId(feiShuMessageCardInfo.getTemplateId());
               feishuMessageCardInfoEntity.setCreateBy(createBy);
               feishuMessageCardInfoEntity.setUpdateBy(createBy);
               feiShuMessageCardInfoMapper.insert(feishuMessageCardInfoEntity);
           }
        }
        return true;
    }


    @Override
    public List<QueryFeiShuMessageCardInfoRespVo> findAll(Long corporateId) {
        QueryWrapper<FeishuMessageCardInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted",1)
                .eq("t.corporate_id", corporateId);
        return feiShuMessageCardInfoMapper.findList(queryWrapper);
    }

    @Override
    public QueryFeiShuMessageCardInfoRespVo findInternalOne(Long corporateId, Long messageCardTypeId) {  QueryWrapper<FeishuMessageCardInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted",1)
                .eq("t.corporate_id", corporateId)
                .eq("t.feishu_message_card_type_id",messageCardTypeId);

        return feiShuMessageCardInfoMapper.findInternalOne(queryWrapper);
    }


}

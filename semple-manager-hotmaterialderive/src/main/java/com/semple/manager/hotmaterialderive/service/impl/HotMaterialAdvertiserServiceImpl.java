package com.semple.manager.hotmaterialderive.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.GetCorporateAgentConfigRespVo;
import com.semple.manager.feign.base.AgentConfigInfoFeignService;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiser;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserMaterial;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialAdvertiserCostMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialAdvertiserMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialAdvertiserMaterialMapper;
import com.semple.manager.hotmaterialderive.resp.vo.QueryAdvAllRespVo;
import com.semple.manager.hotmaterialderive.service.HotMaterialAdvertiserCostService;
import com.semple.manager.hotmaterialderive.service.HotMaterialAdvertiserService;
import com.semple.manager.hotmaterialderive.service.OceanAdService;
import com.semple.manager.hotmaterialderive.service.OceanMaterialService;
import com.semple.manager.hotmaterialderive.service.OceanQianchuanService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class HotMaterialAdvertiserServiceImpl implements HotMaterialAdvertiserService {


    @Autowired
    private AgentConfigInfoFeignService agentConfigInfoFeignService;


    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private OceanMaterialService oceanMaterialService;


    @Autowired
    private OceanAdService oceanAdService;

    @Autowired
    private OceanQianchuanService oceanQianchuanService;


    @Autowired
    private HotMaterialAdvertiserMapper hotMaterialAdvertiserMapper;

    @Autowired
    private HotMaterialAdvertiserMaterialMapper hotMaterialAdvertiserMaterialMapper;


    @Autowired
    private HotMaterialAdvertiserCostMapper hotMaterialAdvertiserCostMapper;

    private static final String TABLE_NAME = "hot_material_advertiser_cost";

    @Override
    public void synAgentAdvertiser(Long corporateId) {
        List<HotMaterialAdvertiser> advertiserList =  hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>().eq(HotMaterialAdvertiser::getDeleted, 1).eq(HotMaterialAdvertiser::getCorporateId, corporateId));
        if(!CollectionUtils.isEmpty(advertiserList)) {
            List<String> advList = new ArrayList<>();
            for (HotMaterialAdvertiser advertiser : advertiserList) {
                advList.add(advertiser.getAdvertiserId());
            }
            hotMaterialAdvertiserCostMapper.deleteByAdvIds(advList,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
            hotMaterialAdvertiserMaterialMapper.deleteByAdvIds(advList);
            hotMaterialAdvertiserMapper.deleteByCorporateId(corporateId);
        }
        List<Long> corporateIds = new ArrayList<>();
        corporateIds.add(corporateId);
        Result<List<GetCorporateAgentConfigRespVo>>  getCorporateAgentConfigResult = agentConfigInfoFeignService.getAgentConfigByCorporateId(corporateIds);
        if(!getCorporateAgentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
            log.error("获取代理商配置信息失败,code:{},msg:{}",getCorporateAgentConfigResult.getCode(),getCorporateAgentConfigResult.getMsg());
            return;
        }
        List<GetCorporateAgentConfigRespVo> corporateAgentConfigRespVos = getCorporateAgentConfigResult.getData();

        for (GetCorporateAgentConfigRespVo corporateAgentConfigRespVo : corporateAgentConfigRespVos) {
            Long agentId = corporateAgentConfigRespVo.getAgentId();
            Long acctId = corporateAgentConfigRespVo.getAcctId();
            String acctTypeClassName =  corporateAgentConfigRespVo.getAcctTypeClassName();
            String accessTokenKey=null;
            switch (acctTypeClassName) {
                case "巨量广告":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,"*");
                    break;
                case "信息流":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,"*");
                    break;
                case "本地推":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,"*");
                    break;
                case "巨量千川":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY,agentId,"*");
                    break;
                case "巨量星图":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,"*");
                    break;
                default:
                    log.info("账户分类：{} 不支持充值", acctTypeClassName);
                    break;
            }
            List<String> accessTokens =   redisUtils.scan(accessTokenKey,-1);
            if(CollectionUtils.isEmpty(accessTokens)){
                log.error("获取到token为空，{}", JsonUtils.toJson(corporateAgentConfigRespVo));
                continue;
            }
            List<String> advList = new ArrayList<>();
            List<Long> advertiserIds = new ArrayList<>();
            String atKey = accessTokens.stream()
                    .filter(token -> {
                        String[] parts = token.split(":");
                        return parts.length > 4 && parts[4].length() > 6;
                    })
                    .findFirst()
                    .orElse(null);
            log.info("获取到accessTokens：{},key{}", JsonUtils.toJson(accessTokens), atKey);
            oceanMaterialService.advertiserSelect(redisUtils.hget(atKey,"accessToken"), acctId, advList, 1,1);

            List<HotMaterialAdvertiser> hotMaterialAdvertisers = new ArrayList<>();
            for (int i = 0; i < advList.size(); i++) {
                if ((i + 1) % 100 == 0) {
                    advertiserIds.add(Long.valueOf(advList.get(i)));
                    if(acctTypeClassName.equals("巨量千川")){
                        Map<String, String> accountInfo = oceanQianchuanService.getAccountInfo(agentId, advertiserIds,1);
                        for (String key : accountInfo.keySet()) {
                            HotMaterialAdvertiser hotMaterialAdvertiser = new HotMaterialAdvertiser();
                            hotMaterialAdvertiser.setAdvertiserId(key);
                            hotMaterialAdvertiser.setAdvertiserName(accountInfo.get(key));
                            hotMaterialAdvertiser.setAgentId(agentId);
                            hotMaterialAdvertiser.setCorporateId(corporateId);
                            hotMaterialAdvertiser.setAcctType("qianchuan");
                            hotMaterialAdvertiser.setCreateTime(new Date());
                            hotMaterialAdvertiser.setCreateBy("1");
                            hotMaterialAdvertisers.add(hotMaterialAdvertiser);
                        }
                    }else if(acctTypeClassName.equals("巨量广告")){
                        Map<String, String> accountInfo = oceanAdService.getAccountInfo(agentId, advertiserIds,1);
                        for (String key : accountInfo.keySet()) {
                            HotMaterialAdvertiser hotMaterialAdvertiser = new HotMaterialAdvertiser();
                            hotMaterialAdvertiser.setAdvertiserId(key);
                            hotMaterialAdvertiser.setAdvertiserName(accountInfo.get(key));
                            hotMaterialAdvertiser.setAgentId(agentId);
                            hotMaterialAdvertiser.setCorporateId(corporateId);
                            hotMaterialAdvertiser.setAcctType("ad");
                            hotMaterialAdvertiser.setCreateTime(new Date());
                            hotMaterialAdvertiser.setCreateBy("1");
                            hotMaterialAdvertisers.add(hotMaterialAdvertiser);
                        }
                    }else {
                        log.info("此账户类型不予处理:{}", acctTypeClassName);
                    }
                    advertiserIds.clear();
                }else{
                    advertiserIds.add(Long.valueOf(advList.get(i)));
                }
            }
            if(!CollectionUtils.isEmpty(advertiserIds)) {
                if(acctTypeClassName.equals("巨量千川")){
                    Map<String, String> accountInfo = oceanQianchuanService.getAccountInfo(agentId, advertiserIds,1);
                    for (String key : accountInfo.keySet()) {
                        HotMaterialAdvertiser hotMaterialAdvertiser = new HotMaterialAdvertiser();
                        hotMaterialAdvertiser.setAdvertiserId(key);
                        hotMaterialAdvertiser.setAdvertiserName(accountInfo.get(key));
                        hotMaterialAdvertiser.setAgentId(agentId);
                        hotMaterialAdvertiser.setAcctType("qianchuan");
                        hotMaterialAdvertiser.setCorporateId(corporateId);
                        hotMaterialAdvertiser.setCreateTime(new Date());
                        hotMaterialAdvertiser.setCreateBy("1");
                        hotMaterialAdvertisers.add(hotMaterialAdvertiser);
                    }
                }else if(acctTypeClassName.equals("巨量广告")){
                    Map<String, String> accountInfo = oceanAdService.getAccountInfo(agentId, advertiserIds,1);
                    for (String key : accountInfo.keySet()) {
                        HotMaterialAdvertiser hotMaterialAdvertiser = new HotMaterialAdvertiser();
                        hotMaterialAdvertiser.setAdvertiserId(key);
                        hotMaterialAdvertiser.setAdvertiserName(accountInfo.get(key));
                        hotMaterialAdvertiser.setAgentId(agentId);
                        hotMaterialAdvertiser.setAcctType("ad");
                        hotMaterialAdvertiser.setCorporateId(corporateId);
                        hotMaterialAdvertiser.setCreateTime(new Date());
                        hotMaterialAdvertiser.setCreateBy("1");
                        hotMaterialAdvertisers.add(hotMaterialAdvertiser);
                    }
                }else{
                    log.info("此账户类型不予处理:{}", acctTypeClassName);
                }
                advertiserIds.clear();
            }
            if(!CollectionUtils.isEmpty(hotMaterialAdvertisers)){
                List<HotMaterialAdvertiser> insertList = new ArrayList<>();
                for (int i = 0; i < hotMaterialAdvertisers.size(); i++) {
                    if ((i + 1) % 500 == 0) {
                        insertList.add(hotMaterialAdvertisers.get(i));
                        hotMaterialAdvertiserMapper.batchInsert(insertList);
                        insertList.clear();
                    }else{
                        insertList.add(hotMaterialAdvertisers.get(i));
                    }
                }
                if(!CollectionUtils.isEmpty(insertList)){
                    hotMaterialAdvertiserMapper.batchInsert(insertList);
                    insertList.clear();
                }
            }
        }
    }

    @Override
    public void synAdvertiserMaterial(Long corporateId) {
        List<HotMaterialAdvertiser> list = hotMaterialAdvertiserMapper.selectList(new LambdaQueryWrapper<HotMaterialAdvertiser>().eq(HotMaterialAdvertiser::getCorporateId, corporateId));
        if (!CollectionUtils.isEmpty(list)) {
            for (HotMaterialAdvertiser advertiser : list){
                if("ad".equals(advertiser.getAcctType())){
                    List<HotMaterialAdvertiserMaterial> materialAdvertisers= new ArrayList<>();
                    oceanAdService.getAdvMaterial(advertiser.getAgentId(), Long.parseLong(advertiser.getAdvertiserId()), materialAdvertisers, 1,1);
                    if(!CollectionUtils.isEmpty(materialAdvertisers)){
                        List<HotMaterialAdvertiserMaterial> insertList = new ArrayList<>();
                        for (int i = 0; i < materialAdvertisers.size(); i++) {
                            if ((i + 1) % 100 == 0) {
                                insertList.add(materialAdvertisers.get(i));
                                hotMaterialAdvertiserMaterialMapper.batchInsert(insertList);
                                insertList.clear();
                            }else{
                                insertList.add(materialAdvertisers.get(i));
                            }
                        }
                        if(!CollectionUtils.isEmpty(insertList)){
                            hotMaterialAdvertiserMaterialMapper.batchInsert(insertList);
                            insertList.clear();
                        }
                    }
                }else if("qianchuan".equals(advertiser.getAcctType())){
                    List<HotMaterialAdvertiserMaterial> materialAdvertisers= new ArrayList<>();
                    oceanQianchuanService.getAdvMaterial(advertiser.getAgentId(), Long.parseLong(advertiser.getAdvertiserId()), materialAdvertisers, 1,1);
                    if(!CollectionUtils.isEmpty(materialAdvertisers)){
                        List<HotMaterialAdvertiserMaterial> insertList = new ArrayList<>();
                        for (int i = 0; i < materialAdvertisers.size(); i++) {
                            if ((i + 1) % 100 == 0) {
                                insertList.add(materialAdvertisers.get(i));
                                hotMaterialAdvertiserMaterialMapper.batchInsert(insertList);
                                insertList.clear();
                            }else{
                                insertList.add(materialAdvertisers.get(i));
                            }
                        }
                        if(!CollectionUtils.isEmpty(insertList)){
                            hotMaterialAdvertiserMaterialMapper.batchInsert(insertList);
                            insertList.clear();
                        }
                    }
                }
            }
        }
    }

    @Override
    public List<QueryAdvAllRespVo> queryAll(Long agentId) {
        return hotMaterialAdvertiserMapper.queryAll(agentId);
    }

    @Override
    public void deleteAdvertiserMaterial(String advertiserId, String materialId,Long corporateId) {
        hotMaterialAdvertiserCostMapper.deleteAdvMaterial(advertiserId,materialId,TABLE_NAME.concat("_").concat(String.valueOf(corporateId)));
        hotMaterialAdvertiserMaterialMapper.deleteAdvMaterial(advertiserId,materialId);
    }

    @Override
    public void addAdvertiserMaterial(String advertiserId, String materialId) {
        HotMaterialAdvertiserMaterial hotMaterialAdvertiserMaterial = new HotMaterialAdvertiserMaterial();
        hotMaterialAdvertiserMaterial.setAdvertiserId(advertiserId);
        hotMaterialAdvertiserMaterial.setMaterialId(materialId);
        hotMaterialAdvertiserMaterial.setDeleted(1);
        hotMaterialAdvertiserMaterial.setCreateTime(new Date());
        hotMaterialAdvertiserMaterial.setCreateBy("系统");
        hotMaterialAdvertiserMaterialMapper.insert(hotMaterialAdvertiserMaterial);
    }
}

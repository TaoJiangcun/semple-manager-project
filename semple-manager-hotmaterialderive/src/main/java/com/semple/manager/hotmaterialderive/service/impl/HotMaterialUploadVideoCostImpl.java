package com.semple.manager.hotmaterialderive.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiser;
import com.semple.manager.hotmaterialderive.bean.HotMaterialUploadVideoCost;
import com.semple.manager.hotmaterialderive.exception.ServiceException;
import com.semple.manager.hotmaterialderive.mapper.AcctTypeInfoMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialAdvertiserMapper;
import com.semple.manager.hotmaterialderive.mapper.HotMaterialUploadVideoCostMapper;
import com.semple.manager.hotmaterialderive.req.vo.AddVideoReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.UploadVideoCostRespVo;
import com.semple.manager.hotmaterialderive.service.HotMaterialAdvertiserCostService;
import com.semple.manager.hotmaterialderive.service.HotMaterialUploadVideoCostService;
import com.semple.manager.hotmaterialderive.service.OceanAdService;
import com.semple.manager.hotmaterialderive.service.OceanQianchuanService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;


@Service
@Slf4j
public class HotMaterialUploadVideoCostImpl implements HotMaterialUploadVideoCostService {


    @Autowired
    private HotMaterialUploadVideoCostMapper hotMaterialUploadVideoCostMapper;


    @Autowired
    private HotMaterialAdvertiserMapper hotMaterialAdvertiserMapper;

    @Autowired
    private OceanQianchuanService oceanQianchuanService;


    @Autowired
    private OceanAdService oceanAdService;


    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private HotMaterialAdvertiserCostService advertiserCostService;


    @Override
    public Page<UploadVideoCostRespVo> queryList(Integer pageIndex, Integer pageSize, Long corporateId) {
        Page page = new Page(pageIndex, pageSize);
        return hotMaterialUploadVideoCostMapper.queryList(page, corporateId);
    }

    @Override
    public void addVideo(AddVideoReqVo reqVo, Long corporateId,String userId) {
        if (StringUtils.isEmpty(reqVo.getAccts())) {
            throw new ServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户必填！");
        }
        String accts = reqVo.getAccts().trim().replaceAll("\n", ",");
        List<Long> materialIds = new ArrayList<>();
        Arrays.stream(accts.split(",")).forEach(acct -> {
            materialIds.add(Long.parseLong(acct));
        });
        AcctTypeInfoRespVo acctTypeInfoRespVo =acctTypeInfoMapper.queryByIds(reqVo.getAcctTypeId());
        String accessTokenKey = null;
        String acctType = null;
        switch (acctTypeInfoRespVo.getAcctTypeClassName()) {
            case "巨量广告":
                acctType = "ad";
                break;
            case "信息流":
                acctType = "xxl";
                break;
            case "本地推":
                acctType = "benditui";
                break;
            case "巨量千川":
                acctType = "qianchuan";
                break;
            case "巨量星图":
                acctType = "star";
                break;
            default:
                log.info("账户分类：{} 不支持充值", acctTypeInfoRespVo.getAcctTypeClassName());
                break;
        }
        List<Long> advertiserIds = new ArrayList<>();
        advertiserIds.add(reqVo.getAdvertiserId());
        Map<String, String> accountInfoMap;
        List<HotMaterialUploadVideoCost> list = new ArrayList<>();
        if ("qianchuan".equals(acctType)){
            accountInfoMap = oceanQianchuanService.getAccountInfo(reqVo.getAgentId(), advertiserIds, 1);
            oceanQianchuanService.getVideoDetail(reqVo.getAdvertiserId(),accountInfoMap.get(String.valueOf(reqVo.getAdvertiserId())),materialIds,
                    list, corporateId,acctType,userId, reqVo.getAgentId(),reqVo.getAcctTypeId(),1, 1);
        }else{
            accountInfoMap = oceanAdService.getAccountInfo(reqVo.getAgentId(), advertiserIds, 1);
            oceanAdService.getVideoDetail(reqVo.getAdvertiserId(),accountInfoMap.get(String.valueOf(reqVo.getAdvertiserId())),materialIds,list,
                    corporateId,acctType,userId, reqVo.getAgentId(),reqVo.getAcctTypeId(),1, 1);
        }

        if(!CollectionUtils.isEmpty(list)){
            hotMaterialUploadVideoCostMapper.batchInsert(list);
            //同步千川消耗数据
            ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synUploadQianchuanAdvertiserCost(corporateId));
            //同步ad消耗数据
            ThreadPoolUtil.getPool().execute(() -> advertiserCostService.synUploadAdAdvertiserCost(corporateId));
        }

    }
}

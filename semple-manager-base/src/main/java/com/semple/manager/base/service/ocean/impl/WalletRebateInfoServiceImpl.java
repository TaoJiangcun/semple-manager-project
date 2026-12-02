package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.WalletRebateInfo;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.WalletRebateInfoMapper;
import com.semple.manager.base.service.ocean.WalletRebateInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.WalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.WalletRebateInfoRespVo;
import org.apache.commons.collections4.CollectionUtils;
import org.json.JSONArray;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;


/**
 * @author feilong
 * @date 2025年03月05日 9:19
 * @description
 */
@Service
public class WalletRebateInfoServiceImpl extends ServiceImpl<WalletRebateInfoMapper, WalletRebateInfo> implements WalletRebateInfoService {

    @Autowired
    private WalletRebateInfoMapper walletRebateInfoMapper;

    @Override
    public WalletRebateInfo insert(AddWalletRebateInfoReqVo addWalletRebateInfoReqVo) {
        WalletRebateInfo walletRebateInfo = new WalletRebateInfo();
        BeanUtils.copyProperties(addWalletRebateInfoReqVo, walletRebateInfo);
        walletRebateInfo.setCreateBy(addWalletRebateInfoReqVo.getCreatedBy());
        walletRebateInfo.setUpdateBy(addWalletRebateInfoReqVo.getCreatedBy());
        // 判断当前返点是否存在
        LambdaQueryWrapper<WalletRebateInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WalletRebateInfo::getWalletId, addWalletRebateInfoReqVo.getWalletId())
                .eq(WalletRebateInfo::getDeleted, 1)
                .in(WalletRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前钱包已存在返点信息，请更新！");
        }
        walletRebateInfo.setEffectiveStatusCode(addWalletRebateInfoReqVo.getEffectiveStatusCode());
        if (!this.save(walletRebateInfo)) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return this.getById(walletRebateInfo.getId());
    }
    @Override
    public Map<String, GetWalletRebateInfoRespVo> queryRebateInfo(QueryWalletRebateInfoReqVo reqVo) {
        Map<String, GetWalletRebateInfoRespVo> map = new HashMap<>();
        List<GetWalletRebateInfoRespVo>  rebateInfoList = walletRebateInfoMapper.queryRebateInfo(reqVo);
        rebateInfoList.forEach(item -> {
            map.put(String.valueOf(item.getWalletId()),item);
        });
        return map;
    }

    @Override
    public Long update(UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo) {
        if (updateWalletRebateInfoReqVo.getEffectiveStatusCode().equals("IN_EFFECTIVE")) {
            // 修改当前生效的返点为失效
            LambdaUpdateWrapper<WalletRebateInfo> walletRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            walletRebateInfoLambdaUpdateWrapper.eq(WalletRebateInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                    .eq(WalletRebateInfo::getWalletId, updateWalletRebateInfoReqVo.getWalletId())
                    .set(WalletRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(WalletRebateInfo::getUpdateBy, updateWalletRebateInfoReqVo.getUpdateBy())
                    .set(WalletRebateInfo::getEndTime, new Date());
            this.update(walletRebateInfoLambdaUpdateWrapper);
        } else if (updateWalletRebateInfoReqVo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")) {
            // 修改当前待生效的返点为失效
            LambdaUpdateWrapper<WalletRebateInfo> walletRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            walletRebateInfoLambdaUpdateWrapper.eq(WalletRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                    .eq(WalletRebateInfo::getWalletId, updateWalletRebateInfoReqVo.getWalletId())
                    .set(WalletRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(WalletRebateInfo::getUpdateBy, updateWalletRebateInfoReqVo.getUpdateBy())
                    .set(WalletRebateInfo::getEndTime, new Date());
            this.update(null, walletRebateInfoLambdaUpdateWrapper);
        }
        // 新增返点
        WalletRebateInfo walletRebateInfo = new WalletRebateInfo();
        walletRebateInfo.setAgentId(updateWalletRebateInfoReqVo.getAgentId());
        walletRebateInfo.setCustId(updateWalletRebateInfoReqVo.getCustId());
        walletRebateInfo.setWalletId(updateWalletRebateInfoReqVo.getWalletId());
        walletRebateInfo.setRebateTypeId(updateWalletRebateInfoReqVo.getRebateTypeId());
        walletRebateInfo.setPrivatePolicy(updateWalletRebateInfoReqVo.getPrivatePolicy());
        walletRebateInfo.setPublicPolicy(updateWalletRebateInfoReqVo.getPublicPolicy());
        walletRebateInfo.setPrivateAfter(updateWalletRebateInfoReqVo.getPrivateAfter());
        walletRebateInfo.setPublicAfter(updateWalletRebateInfoReqVo.getPublicAfter());
        walletRebateInfo.setEffectiveTime(updateWalletRebateInfoReqVo.getEffectiveTime());
        walletRebateInfo.setEffectiveStatusCode(updateWalletRebateInfoReqVo.getEffectiveStatusCode());
        walletRebateInfo.setCreateBy(updateWalletRebateInfoReqVo.getUpdateBy());
        walletRebateInfo.setUpdateBy(updateWalletRebateInfoReqVo.getUpdateBy());
        this.save(walletRebateInfo);
        return walletRebateInfo.getId();
    }

    @Override
    public Boolean delete(Long id, String updateUserId) {
        WalletRebateInfo walletRebateInfo = walletRebateInfoMapper.selectById(id);
        if (walletRebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到钱包返点信息");
        }
        // 已失效的返点不可删除
        if (walletRebateInfo.getEffectiveStatusCode().equals("EXPIRED_EFFECTIVE")) {
            throw new BaseServiceException(ExceptionEnum.REBATE_EFFECTIVE_STATUS_NOT_DELETE);
        }
        LambdaUpdateWrapper<WalletRebateInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(WalletRebateInfo::getId, id)
                .set(WalletRebateInfo::getDeleted, 0)
                .set(WalletRebateInfo::getUpdateBy, updateUserId);
        return this.update(updateWrapper);
    }

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        WalletRebateInfo walletRebateInfo = walletRebateInfoMapper.selectById(id);
        if (walletRebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        // 修改当前生效的返点为失效
        LambdaUpdateWrapper<WalletRebateInfo> walletRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        walletRebateInfoLambdaUpdateWrapper.eq(WalletRebateInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                .eq(WalletRebateInfo::getWalletId, walletRebateInfo.getWalletId())
                .set(WalletRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                .set(WalletRebateInfo::getUpdateBy, walletRebateInfo.getUpdateBy())
                .set(WalletRebateInfo::getEndTime, new Date());
        walletRebateInfoMapper.update(null, walletRebateInfoLambdaUpdateWrapper);
        walletRebateInfo.setUpdateTime(new Date());
        walletRebateInfo.setEffectiveTime(new Date());
        walletRebateInfo.setEffectiveStatusCode("IN_EFFECTIVE");
        return this.updateById(walletRebateInfo);
    }

    @Override
    public List<WalletRebateInfoRespVo> findList(Wrapper<WalletRebateInfo> wrapper) {
        QueryWrapper<WalletRebateInfo> queryWrapper = (QueryWrapper<WalletRebateInfo>) wrapper;
        queryWrapper.eq("t.deleted",1);
        return walletRebateInfoMapper.findList(queryWrapper);
    }

    @Override
    public Page<WalletRebateInfoRespVo> findPage(WalletRebateInfoReqVo reqVo) {
        if (reqVo.getPageSize()== null){
            reqVo.setPageSize(10);
        }
        if (reqVo.getPageIndex()== null){
            reqVo.setPageIndex(1);
        }
        PageRequest pageRequest = PageUtil.buildPageRequest(reqVo.getPageIndex(), reqVo.getPageSize());
        QueryWrapper<WalletRebateInfo> queraWrapper = new QueryWrapper<>();
        queraWrapper.eq("agent_info.corporate_id", reqVo.getCorporateId());
        if (reqVo.getCustId() != null && reqVo.getCustId() > 0L) {
            queraWrapper.eq("t.cust_id", reqVo.getCustId());
        }
        if(StringUtils.hasLength(reqVo.getEffectiveStatus())){
            queraWrapper.eq("t.effective_status_code", reqVo.getEffectiveStatus());
        }
        // 增加返点id搜索
        if(!StringUtils.isEmpty(reqVo.getId())){
            queraWrapper.eq("t.id", reqVo.getId());
        }
        return walletRebateInfoMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queraWrapper);
    }

    @Override
    public List<WalletRebateInfoRespVo> findUpdateRebate(Long corporateId, Long agentId,String walletName, String id, String custId) {
        QueryWrapper<WalletRebateInfo> queraWrapper = new QueryWrapper<>();
        queraWrapper.eq("t.deleted", 1).eq("agent_info.corporate_id", corporateId);
        if (agentId != null) {
            queraWrapper.eq("t.agent_id", agentId);
        }

        if (!StringUtils.isEmpty(id)) {
            queraWrapper.eq("t.id", id);
        }
        if (!StringUtils.isEmpty(custId)) {
            queraWrapper.eq("t.cust_id", custId);
        }
        if (!StringUtils.isEmpty(walletName)) {
            queraWrapper.and(q->q.like("s1.wallet_name", walletName).or().eq("s1.wallet_id", walletName));
        }
        List<WalletRebateInfoRespVo> updateRebate = walletRebateInfoMapper.findUpdateRebate(queraWrapper);
        if (CollectionUtils.isNotEmpty(updateRebate)){
            updateRebate.forEach(updateRebateInfo -> {
                if (StringUtils.isEmpty(updateRebateInfo.getBusinessLinesStr())){
                    return;
                }
                JSONArray businessLinesJA = new JSONArray(updateRebateInfo.getBusinessLinesStr());
                List<String> businessLines = new ArrayList<>();
                for (int i = 0; i < businessLinesJA.length(); i++){
                    if (businessLinesJA.getString(i).equals("AD")){
                        businessLines.add("巨量广告");
                    } else if (businessLinesJA.getString(i).equals("ECP")){
                        businessLines.add("巨量千川");
                    } else if (businessLinesJA.getString(i).equals("LOCAL_ADS")){
                        businessLines.add("巨量本地推");
                    }
                }
                updateRebateInfo.setBusinessLines(businessLines);
            });
        }
        return updateRebate;
    }

    @Override
    public List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long custId, String id) {
        QueryWrapper<WalletRebateInfo> queraWrapper = new QueryWrapper<>();
        queraWrapper.eq("agent_info.corporate_id", corporateId);
        if (custId != null && custId > 0L) {
            queraWrapper.eq("t.cust_id", custId);
        }
        if(!StringUtils.isEmpty(id)){
            queraWrapper.eq("t.id", id);
        }
        return walletRebateInfoMapper.findGroupByEffectiveStatusCount(queraWrapper);
    }
}

package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.SettleAdvInfo;
import com.semple.manager.base.bean.vo.SettleAdvInfoRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.SettleStandardEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.ocean.SettleAdvInfoMapper;
import com.semple.manager.base.service.ocean.SettleAdvInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.ExportSettleAdvFailRecordVo;
import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.SettleAdvInfoRespVo;
import com.semple.manager.utils.util.ExcelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SettleAdvInfoServiceImpl extends ServiceImpl<SettleAdvInfoMapper, SettleAdvInfo> implements SettleAdvInfoService {



    @Autowired
    private BaseConfig baseConfig;


    @Autowired
    private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    @Override
    public List<SettleAdvInfoRespVo> queryList(String id) {
        return baseMapper.queryList(id);
    }


    @Override
    public Map<String,Object> importExcel(String filePath, String calculateType, String custId,Long corporateId,String userId) {
        // 判断文件是否存在
        String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + filePath;
        File file = new File(path);
        if (!file.exists()) {
            throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
        }
        try {
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<SettleAdvInfoRecordVo> settleAdvInfoList = ExcelUtils.readExcel(inputStream, SettleAdvInfoRecordVo.class, 1);

            // 根据 advertiserId 去重
            List<SettleAdvInfoRecordVo> distinctList = settleAdvInfoList.stream()
                    .filter(vo -> vo.getAdvertiserId() != null) // 排除 advertiserId 为 null 的数据
                    .collect(Collectors.toMap(
                            SettleAdvInfoRecordVo::getAdvertiserId, // 以 advertiserId 作为 key
                            vo -> vo,                               // value 为当前对象
                            (existing, replacement) -> existing    // 如果 key 冲突，保留第一个对象
                    ))
                    .values()
                    .stream()
                    .collect(Collectors.toList()); // 转换为 List

            List<Long> ids = new ArrayList<>();
            for (SettleAdvInfoRecordVo recordVo : distinctList){
                ids.add(Long.parseLong(recordVo.getAdvertiserId().trim()));
            }
            List<GetAdvertiserInfoRespVo> acctInfoList = advertiserAcctInfoMapper.queryByAdvId(ids,corporateId);
            Map<String, GetAdvertiserInfoRespVo> acctInfoMap = new HashMap<>();
            BigDecimal totalCostAmount = BigDecimal.ZERO;
            for (GetAdvertiserInfoRespVo acctInfo : acctInfoList) {
                acctInfoMap.put(String.valueOf(acctInfo.getAdvertiserId()), acctInfo);
            }
            List<SettleAdvInfoRespVo> advInfoList = new ArrayList<>();

            //失败记录
            for (SettleAdvInfoRecordVo recordVo : distinctList) {
                GetAdvertiserInfoRespVo acctInfo = acctInfoMap.get(recordVo.getAdvertiserId());
                if (acctInfo == null) {
                    log.info("广告账户未找到，{}", recordVo.getAdvertiserId());
                    continue;
                }
                if (!acctInfo.getCustId().equals(custId)){
                    log.info("广告账户不属于当前客户，{}", recordVo.getAdvertiserId());
                    continue;
                }
                if (recordVo.getCostAmount() == null){
                    log.info("消耗金额为空，{}", recordVo.getAdvertiserId());
                    continue;
                }
                if (StringUtils.isEmpty(recordVo.getSettleStandard())){
                    log.info("结算标准为空，{}", recordVo.getAdvertiserId());
                    continue;
                }
                if (recordVo.getServiceFeesRate() ==null){
                    log.info("服务费点数为空，{}", recordVo.getAdvertiserId());
                    continue;
                }
                SettleAdvInfoRespVo settleAdvInfo = new SettleAdvInfoRespVo();
                settleAdvInfo.setId(String.valueOf(IdWorker.getId()));
                settleAdvInfo.setSettleStandard(SettleStandardEnum.getTypeByName(recordVo.getSettleStandard()));
                settleAdvInfo.setAdvertiserId(recordVo.getAdvertiserId());
                settleAdvInfo.setAdvertiserName(acctInfo.getAdvertiserName());
                settleAdvInfo.setServiceFeesRate(recordVo.getServiceFeesRate());
                settleAdvInfo.setAgentId(acctInfo.getAgentId());
                settleAdvInfo.setAcctTypeId(acctInfo.getAcctTypeId());
                settleAdvInfo.setCostAmount(recordVo.getCostAmount());
                settleAdvInfo.setAgentName(acctInfo.getAgentName());
                settleAdvInfo.setAcctTypeName(acctInfo.getAcctTypeName());
                BigDecimal serviceFeesAmount = BigDecimal.ZERO;
                if (calculateType.equals(BaseConstant.SETTLE_CALCULATE_TYPE_COST)) {
                    serviceFeesAmount = recordVo.getCostAmount().multiply(recordVo.getServiceFeesRate().divide(BigDecimal.valueOf(100)));
                } else if (calculateType.equals(BaseConstant.SETTLE_CALCULATE_TYPE_COST_ADD_SERVICEFEES)) {
                    //如果计算方式是 消耗+服务费时 则服务费计算方式为“消耗*（1+费率）”
                    serviceFeesAmount = recordVo.getCostAmount().multiply(recordVo.getServiceFeesRate().divide(BigDecimal.valueOf(100)).add(BigDecimal.ONE));
                } else {
                    log.error("计算方式类型错误");
                }
                totalCostAmount = totalCostAmount.add(serviceFeesAmount);
                settleAdvInfo.setServiceFeesAmount(serviceFeesAmount);
                advInfoList.add(settleAdvInfo);
            }

            Map<String,Object> result = new HashMap<>();
            result.put("totalCostAmount",totalCostAmount);
            result.put("list", advInfoList);
            return result;
        } catch (Exception e) {
            log.error("导入运营结算账户异常，{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "导入失败");
        }
    }


    public ExportSettleAdvFailRecordVo buildFailRecord(SettleAdvInfoRecordVo recordVo, String failReason) {
        ExportSettleAdvFailRecordVo exportCustomerInfoFailRecordVo = BeanUtil.copyProperties(recordVo, ExportSettleAdvFailRecordVo.class);
        exportCustomerInfoFailRecordVo.setFailReason(failReason);
        return exportCustomerInfoFailRecordVo;
    }

    @Override
    public Integer delete(String id) {
        return baseMapper.deleteById(id);
    }
}

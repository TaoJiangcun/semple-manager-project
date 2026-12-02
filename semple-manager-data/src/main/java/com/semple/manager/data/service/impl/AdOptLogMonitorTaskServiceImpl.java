package com.semple.manager.data.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.ImportAdvertiserExcelReqVo;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogMonitorTask;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.bean.AdvAcctMonitor;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.AdvMonitorImportBean;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.mapper.AdOptLogMonitorTaskMapper;
import com.semple.manager.data.mapper.AdvAcctMonitorMapper;
import com.semple.manager.data.service.AdOptLogMonitorTaskService;
import com.semple.manager.data.service.OptLogMonitorJobService;
import com.semple.manager.data.vo.req.AddAdvAcctReqVo;
import com.semple.manager.data.vo.req.AddMonitorTaskReqVo;
import com.semple.manager.data.vo.req.AdvAcctMonitorReqVo;
import com.semple.manager.data.vo.req.QueryMonitorTaskListReqVo;
import com.semple.manager.data.vo.resp.QueryMonitorTaskListRespVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdOptLogMonitorTaskServiceImpl implements AdOptLogMonitorTaskService {


    @Autowired
    private AdOptLogMonitorTaskMapper adOptLogMonitorTaskMapper;

    @Autowired
    private AdvAcctMonitorMapper advAcctMonitorMapper;

    @Autowired
    private DataConfig dataConfig;


    @Autowired
    private OptLogMonitorJobService optLogMonitorJobService;

    @Override
    public Long addTask(AddMonitorTaskReqVo addTaskReqVo) {
        AdOptLogMonitorTask adOptLogTask = new AdOptLogMonitorTask();
        adOptLogTask.setAccts(addTaskReqVo.getAccts());
        adOptLogTask.setStartTime(addTaskReqVo.getStartTime());
        adOptLogTask.setEndTime(addTaskReqVo.getEndTime());
        adOptLogTask.setTaskStatus(1);
        adOptLogTask.setAgentType(addTaskReqVo.getAgentType());
        adOptLogTask.setRemark(addTaskReqVo.getRemark());
        adOptLogTask.setCountTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATE_FORMAT));
        adOptLogTask.setDeleted(1);
        adOptLogTask.setAcctType(addTaskReqVo.getAcctType());
        adOptLogTask.setCreateTime(new Date());
        adOptLogTask.setPlatform(addTaskReqVo.getPlatform());

        adOptLogMonitorTaskMapper.insert(adOptLogTask);
        if (!CollectionUtils.isEmpty(addTaskReqVo.getAdvAcctList())) {
            List<AdvAcctMonitor> advAcctList = new ArrayList<>();
            for (AdvAcctMonitorReqVo acctMonitorReqVo : addTaskReqVo.getAdvAcctList()) {
                AdvAcctMonitor advAcctMonitor = new AdvAcctMonitor();
                advAcctMonitor.setAdvId(acctMonitorReqVo.getAdvId());
                advAcctMonitor.setAddTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATETIME_SHORT_FORMAT));
                advAcctMonitor.setTaskId(adOptLogTask.getId());
                advAcctMonitor.setAdvertiserSubject(acctMonitorReqVo.getAdvertiserSubject());
                advAcctMonitor.setAdvBusiness(acctMonitorReqVo.getAdvBusiness());
                advAcctMonitor.setAdvChannel(acctMonitorReqVo.getAdvChannel());
                advAcctMonitor.setAdvMedium(acctMonitorReqVo.getAdvMedium());
                advAcctMonitor.setAdvSupport(acctMonitorReqVo.getAdvSupport());
                advAcctMonitor.setAddType(acctMonitorReqVo.getAddType());
                advAcctMonitor.setAcctType(acctMonitorReqVo.getAcctType());
                advAcctMonitor.setPlatform(addTaskReqVo.getPlatform());
                advAcctMonitor.setAgentType(acctMonitorReqVo.getAgentType());
                advAcctList.add(advAcctMonitor);
            }
            if (!CollectionUtils.isEmpty(advAcctList)) {
                advAcctMonitorMapper.batchInsert(advAcctList);
            }
        }
        return adOptLogTask.getId();
    }

    @Override
    public void updateTask(AdOptLogMonitorTask adOptLogMonitorTask) {
        adOptLogMonitorTaskMapper.updateById(adOptLogMonitorTask);
    }

    @Override
    public Page<QueryMonitorTaskListRespVo> queryList(QueryMonitorTaskListReqVo reqVo) {
        Page<QueryMonitorTaskListReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        return adOptLogMonitorTaskMapper.queryList(page, reqVo);
    }

    @Override
    public void retry(Long id) {
        AdOptLogMonitorTask adOptLogTask = adOptLogMonitorTaskMapper.selectById(id);
        if (adOptLogTask != null) {
            if (adOptLogTask.getAccts().equals("固定账户")) {
                optLogMonitorJobService.generateAdLog(adOptLogTask.getPlatform(),adOptLogTask.getAgentType(), adOptLogTask.getId(), DataConstants.GENERATE_TYPE_AUTO, null,adOptLogTask.getCountTime(),adOptLogTask.getCountTime());
            } else {
                List<String> list = new ArrayList<>(Arrays.asList(adOptLogTask.getAccts().split(",")));
                List<AdvAcctMonitor> advAcctList = advAcctMonitorMapper.selectList(new LambdaQueryWrapper<AdvAcctMonitor>().in(AdvAcctMonitor::getAdvId, list));
                Map<String, AdvAcctMonitor> advAcctMap = CollectionUtils.isEmpty(advAcctList)? Collections.EMPTY_MAP:advAcctList.stream().collect(Collectors.toMap(AdvAcctMonitor::getAdvId, AdvAcctMonitor -> AdvAcctMonitor));
                List<AdvAcctMonitor> acctMonitorList = new ArrayList<>();
                for (String advId : list){
                    if (advAcctMap.containsKey(advId)){
                        AdvAcctMonitor advAcctMonitor = advAcctMap.get(advId);
                        acctMonitorList.add(advAcctMonitor);
                    }else{
                        AdvAcctMonitor advAcctMonitor = new AdvAcctMonitor();
                        advAcctMonitor.setAdvId(advId);
                        advAcctMonitor.setAcctType(adOptLogTask.getAcctType());
                        advAcctMonitor.setAgentType(adOptLogTask.getAgentType());
                        acctMonitorList.add(advAcctMonitor);
                    }
                }
                optLogMonitorJobService.generateAdLog(adOptLogTask.getPlatform(),adOptLogTask.getAgentType(), adOptLogTask.getId(), DataConstants.GENERATE_TYPE_MANUAL, acctMonitorList,adOptLogTask.getStartTime(),adOptLogTask.getEndTime());
            }
        }
    }

    @Override
    public String uploadImportExcel(MultipartFile multipartFile) {
        if (multipartFile.isEmpty()) {
            throw new DataServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "参数不可为空");
        }
        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String historyFileName = originalFilename.substring(0, originalFilename.lastIndexOf("."));
        String fileName = historyFileName + System.currentTimeMillis() + suffix;
        String path = dataConfig.customerDownloadPath + "file/uploadfile/data/optlog/" + fileName;
        try {
            multipartFile.transferTo(new File(path));
        } catch (IOException e) {
            log.error("上传广告账户记录失败{}", e);
            throw new DataServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        return fileName;
    }

    @Override
    public void uploadImportExcel(String fileName,String agentType, String platform) {
        // 判断文件是否存在
        String path = dataConfig.customerDownloadPath + "file/uploadfile/data/optlog/" + fileName;
        File file = new File(path);
        if (!file.exists()) {
            throw new DataServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "文件不存在");
        }
        try {
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<AdvMonitorImportBean> importRecordVos = ExcelUtils.readExcel(inputStream, AdvMonitorImportBean.class, 1);
            if (CollectionUtils.isEmpty(importRecordVos)) {
                return;
            }
            if (importRecordVos.size() > 10000) {
                throw new DataServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传10000条记录");
            }


            log.info("导入的记录数：{}", JsonUtils.toJson(importRecordVos));
            // 根据 advId 去重
            List<AdvMonitorImportBean> distinctList = importRecordVos.stream()
                    .filter(vo -> vo.getAdvId() != null) // 排除 advertiserId 为 null 的数据
                    .collect(Collectors.toMap(
                            AdvMonitorImportBean::getAdvId, // 以 advertiserId 作为 key
                            vo -> vo,                               // value 为当前对象
                            (existing, replacement) -> existing    // 如果 key 冲突，保留第一个对象
                    ))
                    .values()
                    .stream()
                    .collect(Collectors.toList()); // 转换为 List

            log.info("去重后的记录数：{}", JsonUtils.toJson(distinctList));
            List<String> uniqueAdvIds = distinctList.stream()
                    .map(AdvMonitorImportBean::getAdvId)
                    .distinct()
                    .collect(Collectors.toList());
            if (advAcctMonitorMapper.selectCount(new QueryWrapper<AdvAcctMonitor>().in("adv_id", uniqueAdvIds)) > 0) {
                throw new DataServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "导入的广告账户ID已存在");
            }

            List<AdvAcctMonitor> advAcctList = new ArrayList<>();
            for (AdvMonitorImportBean importRecordVo : distinctList) {
                String advId = importRecordVo.getAdvId().replaceAll("\\s|\\r|\\n|\\t|\u00A0", "");
                if (advId.length() >10 && StringUtils.isEmpty(importRecordVo.getAcctType())){
                    throw new DataServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户类型不能为空");
                }
                AdvAcctMonitor advAcctMonitor = new AdvAcctMonitor();
                advAcctMonitor.setAdvertiserSubject(importRecordVo.getAdvertiserSubject());
                advAcctMonitor.setAdvId(advId);
                if (importRecordVo.getAcctType().equals("ad")){
                    advAcctMonitor.setAcctType("ad");
                    advAcctMonitor.setPlatform(DataConstants.PLATFORM_TYPE_OCEAN);
                }else if (importRecordVo.getAcctType().equals("千川")){
                    advAcctMonitor.setAcctType("qianchuan");
                    advAcctMonitor.setPlatform(DataConstants.PLATFORM_TYPE_OCEAN);
                }else if (importRecordVo.getAcctType().equals("本地推")){
                    advAcctMonitor.setAcctType("benditui");
                    advAcctMonitor.setPlatform(DataConstants.PLATFORM_TYPE_OCEAN);
                }else if(platform.equals(DataConstants.PLATFORM_TYPE_XHS)) {
                    advAcctMonitor.setAcctType("jg");
                    advAcctMonitor.setPlatform(DataConstants.PLATFORM_TYPE_XHS);
                }else if (platform.equals(DataConstants.PLATFORM_TYPE_TX)){
                    advAcctMonitor.setPlatform(DataConstants.PLATFORM_TYPE_TX);
                }
                advAcctMonitor.setAddTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATETIME_FORMAT));
                advAcctMonitor.setAdvChannel(importRecordVo.getAdvChannel());
                advAcctMonitor.setAdvBusiness(importRecordVo.getAdvBusiness());
                advAcctMonitor.setAdvMedium(importRecordVo.getAdvMedium());
                advAcctMonitor.setAdvSupport(importRecordVo.getAdvSupport());
                advAcctMonitor.setAddType("1");
                advAcctMonitor.setAgentType(agentType);
                advAcctList.add(advAcctMonitor);
            }
            advAcctMonitorMapper.batchInsert(advAcctList);
        } catch (DataServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("导入广告账户记录失败{}", ExceptionUtils.getStackTrace(e));
            throw new DataServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }
}

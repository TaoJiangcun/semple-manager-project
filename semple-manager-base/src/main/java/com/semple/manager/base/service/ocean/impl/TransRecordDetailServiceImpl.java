package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.ocean.TransRecordDetail;
import com.semple.manager.base.bean.vo.ExportTransDetailVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.CustomerReserveAcctMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.ocean.TransRecordDetailMapper;
import com.semple.manager.base.service.ocean.AgentInfoService;
import com.semple.manager.base.service.ocean.TransRecordDetailService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import com.semple.manager.utils.util.ExcelUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @ClassName TransRecordDetailServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 10:09
 * @Version 1.0
 */
@Service
@Slf4j
public class TransRecordDetailServiceImpl implements TransRecordDetailService {

    @Autowired
    private TransRecordDetailMapper transRecordDetailMapper;

    @Autowired
    private BaseConfig baseConfig;

    @Autowired(required = false)
    private HttpServletRequest request;

    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;

    @Autowired
    private AgentInfoService agentInfoService;

    @Autowired
    private CustomerInfoMapper customerInfoMapper;

    @Autowired
    private SysUserMapper sysUserMapper;


    @Override
    public void batchInser(List<AddTransRecordDetailReqVo> list) {
        List<TransRecordDetail> detailList = new ArrayList<TransRecordDetail>();
        for (AddTransRecordDetailReqVo reqVo : list) {
            TransRecordDetail transRecordDetail = new TransRecordDetail();
            BeanUtils.copyProperties(reqVo, transRecordDetail);
            detailList.add(transRecordDetail);
        }
        transRecordDetailMapper.batchInsert(detailList);
    }

    @Override
    public List<QueryTransDetailRespVo> queryList(String tranId) {
            List<QueryTransDetailRespVo> list =  transRecordDetailMapper.queryList(tranId);
            //资金账户名称
            List<String> customerReserveIds = list.stream().map(QueryTransDetailRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Map<String, CustomerReserveAcct> customerReserveAcctMap = CollectionUtil.isNotEmpty(customerReserveIds) ? customerReserveAcctMapper.queryByIds(customerReserveIds).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity())) : Collections.EMPTY_MAP;
            list.forEach(x -> {
                if (customerReserveAcctMap.containsKey(x.getCustomerReserveId())) {
                    CustomerReserveAcct customerReserveAcct = customerReserveAcctMap.get(x.getCustomerReserveId());
                    x.setCustomerReserveName(customerReserveAcct.getDeleted() == 1 ? customerReserveAcct.getName() : customerReserveAcct.getName() + "（已删除）");
                }
            });
        return list;
    }

    @Override
    public String exportData(QueryTransDetailReqVo reqVo) {
        if(!StringUtils.isEmpty(reqVo.getAdvAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getAdvAcct().trim());
            if (matcher.matches()) {
                reqVo.setAdvertiserId(Long.parseLong(reqVo.getAdvAcct()));
            }else{
                reqVo.setAdvertiserName(reqVo.getAdvAcct());
            }
        }
        if(!CollectionUtils.isEmpty(reqVo.getTranTime())){
            if(reqVo.getTranTime().size()==1) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
            }else if(reqVo.getTranTime().size()==2){
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
                reqVo.setTranEndTime(reqVo.getTranTime().get(1));
            }
        }

        try {

            reqVo.setCorporateId(Long.valueOf(request.getHeader("corporateId")));
            List<ExportTransDetailVo> exportList =  transRecordDetailMapper.queryAll(reqVo);
            String name = String.valueOf(System.currentTimeMillis()) + ".xlsx";
            String path = "file".concat(File.separator).concat("downloadfile").concat(File.separator).concat("transDetailRecord").concat(File.separator);
            File filePath = new File(baseConfig.customerDownloadPath.concat(path));
            if (!filePath.exists()) {
                filePath.mkdirs();
            }
            String allPath = baseConfig.customerDownloadPath.concat(path).concat(name);
            FileOutputStream fileOutputStream = new FileOutputStream(new File(allPath));
            ExcelUtils.writeExcel(exportList, ExportTransDetailVo.class, fileOutputStream);

            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String endpoint = baseConfig.tosEndpoint;
            String region = baseConfig.tosRegion;
            String bucketName = baseConfig.tosBucketName;
            String objectKey = "transRecord".concat("/").concat(name);
            FileTosUploadUtil.uploadLargeFile(region,endpoint,bucketName,allPath,objectKey);
            return tosVideoBucketDomain.concat(objectKey);
        }catch (Exception e){
            log.error("导出交易记录excel 异常：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Page<QueryTransDetailRespVo> queryPage(QueryTransRecordListReqVo reqVo) {
        if (!CollectionUtils.isEmpty(reqVo.getTranTime())) {
            if (reqVo.getTranTime().size() == 1) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
            } else if (reqVo.getTranTime().size() == 2) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
                reqVo.setTranEndTime(reqVo.getTranTime().get(1));
            }
        }

        //是否连表
        boolean join = false;
        if (reqVo.getTranStatus() != null || !StringUtils.isAllBlank(reqVo.getTranType(), reqVo.getTranInAcct(), reqVo.getTranOutAcct(), reqVo.getTranStartTime(), reqVo.getTranEndTime()) || reqVo.getOrderType() != null) {
            join = true;
        }
        reqVo.setJoin(join);

        //可以看到的代理商数据
        List<Long> agentIdList = agentInfoService.queryAgentIdByCorporateIdAndPlatform(reqVo.getCorporateId(), null);
        reqVo.setAgents(agentIdList);

        Page<QueryTransDetailRespVo> respVoPage = transRecordDetailMapper.queryPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
        if (CollectionUtil.isEmpty(respVoPage.getRecords())) {
            return respVoPage;
        }

        //客户
        List<String> custIds = respVoPage.getRecords().stream().map(QueryTransDetailRespVo::getCustId).distinct().collect(Collectors.toList());
        List<CustomerInfo> customerInfoList = customerInfoMapper.selectBatchIds(custIds);
        Map<String, String> custMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));

        //客户负责人
        List<String> responsIds = customerInfoList.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList());
        List<SysUser> sysUserList = sysUserMapper.selectBatchIds(responsIds);
        Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        //资金账户
        List<String> customerReserveIds = respVoPage.getRecords().stream().map(QueryTransDetailRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
        Map<String, CustomerReserveAcct> reserveAcctMap = customerReserveAcctMapper.queryByIds(customerReserveIds).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity()));

        respVoPage.getRecords().forEach(x -> {
            x.setCustName(custMap.get(x.getCustId()));
            String responsId = custResponseMap.get(x.getCustId());
            x.setResponsName(userMap.get(responsId));
            CustomerReserveAcct customerReserveAcct = reserveAcctMap.get(x.getCustomerReserveId());
            if (customerReserveAcct != null) {
                x.setCustomerReserveName(customerReserveAcct.getName());
                x.setCustomerReserveType(ObjectUtil.equals(customerReserveAcct.getBusinessType(), "BUSINESS_TO_BUSINESS") ? "对公" : "对私");
            }
        });

        return respVoPage;
    }

    @Override
    public List<GetTransRecordRebateRespVo> getRebate(String id) {
        return transRecordDetailMapper.getRebateInfo(id);
    }
}

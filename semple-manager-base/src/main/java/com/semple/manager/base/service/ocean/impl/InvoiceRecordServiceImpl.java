package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.InvoiceRecord;
import com.semple.manager.base.bean.vo.ExportInvoiceRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.InvoiceRecordMapper;
import com.semple.manager.base.service.ocean.InvoiceRecordService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.QueryInvoiceRecordReqVo;
import com.semple.manager.base.vo.resp.QueryInvoiceRecordRespVo;
import com.semple.manager.utils.util.ExcelUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/**
 * @author longfei
 * @classname InvoiceRecordServiceImpl
 * @date 2024-11-15 16:20
 * @description 开票记录表
 */
@Service
public class InvoiceRecordServiceImpl extends ServiceImpl<InvoiceRecordMapper, InvoiceRecord> implements InvoiceRecordService {

    @Autowired
    private InvoiceRecordMapper invoiceRecordMapper;


    @Autowired
    private BaseConfig baseConfig;
    @Override
    public Page<QueryInvoiceRecordRespVo> findInvoiceRecordPage(QueryInvoiceRecordReqVo reqVo) {
        PageRequest pageRequest = PageUtil.buildPageRequest(reqVo.getPageIndex(), reqVo.getPageSize());
        QueryWrapper<InvoiceRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", reqVo.getCorporateId()).orderByDesc("t.create_time");
        if (StringUtils.hasLength(reqVo.getCustId())) {
            queryWrapper.eq("t.cust_id", reqVo.getCustId());
        }

        Page<QueryInvoiceRecordRespVo> queryInvoiceRecordRespVoPage = invoiceRecordMapper.findInvoiceRecordPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);

//        if (CollectionUtil.isNotEmpty(queryInvoiceRecordRespVoPage.getRecords())) {
//            LambdaQueryWrapper<RecipientInfo> qryWrapper = new LambdaQueryWrapper<>();
//            qryWrapper.eq(RecipientInfo::getAccountTypeCode, "BUSINESS_TO_BUSINESS");
//            List<RecipientInfo> recipientInfoList = recipientInfoMapper.selectList(qryWrapper);
//            Map<String, List<RecipientInfo>> reciptMap = recipientInfoList.stream().collect(Collectors.groupingBy(RecipientInfo::getComToken));
//
//            queryInvoiceRecordRespVoPage.getRecords().stream().forEach(item -> {
//                if (reciptMap.containsKey(item.getInvoiceSubject())) {
//                    item.setReceiptName(reciptMap.get(item.getInvoiceSubject()).get(0).getReceiptName());
//                }
//            });
//        }

        return queryInvoiceRecordRespVoPage;
    }

    @Override
    public String exportInvoiceRecord(Long corporateId, String custId) {
        QueryWrapper<InvoiceRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", corporateId).orderByDesc("t.create_time");
        if (StringUtils.hasLength(custId)){
            queryWrapper.eq("t.cust_id", custId);
        }
        List<ExportInvoiceRecordVo> exportInvoiceRecordVos = invoiceRecordMapper.exportInvoiceRecord(queryWrapper);
        String savePath = baseConfig.customerDownloadPath + "file/downloadfile/invoiceRecord/";
        File file = new File(savePath);
        if (!file.exists()){
            file.mkdirs();
        }
        String saveFileName = "开票记录"+ System.currentTimeMillis() + ".xlsx";
        File saveFile = new File(savePath+saveFileName);
        FileOutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(exportInvoiceRecordVos, ExportInvoiceRecordVo.class,outputStream);
            // 上传到oss
            String objectKey = "invoiceRecord".concat("/").concat(saveFileName);
            String allPath = savePath+saveFileName;
            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion,baseConfig.tosEndpoint, baseConfig.tosBucketName,allPath,objectKey);
            return baseConfig.tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导入文件异常:", e);
            throw new BaseServiceException(ExceptionEnum.FILE_EXPORT_ERROR);
        }
    }
}

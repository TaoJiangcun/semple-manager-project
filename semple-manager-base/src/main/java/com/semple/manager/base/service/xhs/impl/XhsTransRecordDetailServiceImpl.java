package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.vo.ExportTransDetailVo;
import com.semple.manager.base.bean.xhs.XhsTransRecordDetail;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.xhs.XhsTransRecordDetailMapper;
import com.semple.manager.base.service.xhs.XhsTransRecordDetailService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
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
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author zengzhewen
 * @date 2025/3/20 10:20
 * @description: 小红书转账交易明细记录
 */
@Service
@Slf4j
public class XhsTransRecordDetailServiceImpl extends ServiceImpl<XhsTransRecordDetailMapper, XhsTransRecordDetail> implements XhsTransRecordDetailService {

    @Autowired
    private BaseConfig baseConfig;


    @Autowired(required = false)
    private HttpServletRequest request;


    @Override
    public void batchInser(List<AddTransRecordDetailReqVo> list) {
        List<XhsTransRecordDetail> detailList = new ArrayList<>();
        for (AddTransRecordDetailReqVo reqVo : list) {
            XhsTransRecordDetail transRecordDetail = new XhsTransRecordDetail();
            BeanUtils.copyProperties(reqVo, transRecordDetail);
            detailList.add(transRecordDetail);
        }
        baseMapper.batchInsert(detailList);
    }

    @Override
    public Page<QueryTransDetailRespVo> queryList(QueryTransDetailReqVo reqVo) {
        if (!StringUtils.isEmpty(reqVo.getAdvAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getAdvAcct().trim());
            if (matcher.matches()) {
                reqVo.setAdvertiserId(Long.parseLong(reqVo.getAdvAcct()));
            } else {
                reqVo.setAdvertiserName(reqVo.getAdvAcct());
            }
        }
        if (!CollectionUtils.isEmpty(reqVo.getTranTime())) {
            if (reqVo.getTranTime().size() == 1) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
            } else if (reqVo.getTranTime().size() == 2) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
                reqVo.setTranEndTime(reqVo.getTranTime().get(1));
            }
        }
        reqVo.setCorporateId(Long.valueOf(request.getHeader("corporateId")));
        Page<QueryTransDetailReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        return baseMapper.queryList(page, reqVo);
    }

    @Override
    public Page<QueryTransDetailRespVo> queryPage(SupplementPageReqVo reqVo) {
        return baseMapper.queryPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
    }

    @Override
    public String exportData(QueryTransDetailReqVo reqVo) {
        if (!StringUtils.isEmpty(reqVo.getAdvAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getAdvAcct().trim());
            if (matcher.matches()) {
                reqVo.setAdvertiserId(Long.parseLong(reqVo.getAdvAcct()));
            } else {
                reqVo.setAdvertiserName(reqVo.getAdvAcct());
            }
        }
        if (!CollectionUtils.isEmpty(reqVo.getTranTime())) {
            if (reqVo.getTranTime().size() == 1) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
            } else if (reqVo.getTranTime().size() == 2) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
                reqVo.setTranEndTime(reqVo.getTranTime().get(1));
            }
        }

        try {
            reqVo.setCorporateId(Long.valueOf(request.getHeader("corporateId")));
            List<ExportTransDetailVo> exportList = baseMapper.queryAll(reqVo);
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
            FileTosUploadUtil.uploadLargeFile(region, endpoint, bucketName, allPath, objectKey);
            return tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导出交易记录excel 异常：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public List<GetTransRecordRebateRespVo> getRebate(String id) {
        return baseMapper.getRebateInfo(id);
    }
}

package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.ApprovalMatchFailRecord;
import com.semple.manager.base.bean.ocean.CustomerPayRecord;
import com.semple.manager.base.bean.ocean.PayRecordApproval;
import com.semple.manager.base.bean.vo.UploadPayRecordApproveVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CustomerPayRecordMapper;
import com.semple.manager.base.mapper.ocean.PayRecordApprovalMapper;
import com.semple.manager.base.service.ocean.ApprovalMatchFailRecordService;
import com.semple.manager.base.service.ocean.PayRecordApprovalService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.QueryPayRecordApproveListReqVo;
import com.semple.manager.base.vo.resp.QueryApprovalFaillListRespVo;
import com.semple.manager.base.vo.resp.QueryPayRecordApprovalListRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @ClassName PayRecordApproveServiceImpl
 * @Description 打款记录审核
 * @Author aofaming
 * @Date 2024/8/5 15:02
 * @Version 1.0
 */
@Service
@Slf4j
public class PayRecordApprovalServiceImpl implements PayRecordApprovalService {

    @Autowired
    private PayRecordApprovalMapper payRecordApprovalMapper;


    @Autowired(required = false)
    private HttpServletRequest request;
    @Autowired
    private CustomerPayRecordMapper customerPayRecordMapper;

    @Autowired
    private ApprovalMatchFailRecordService approvalMatchFailRecordService;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public Page<QueryPayRecordApprovalListRespVo> queryList(QueryPayRecordApproveListReqVo reqVo) {
        Page<QueryPayRecordApproveListReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        return payRecordApprovalMapper.queryList(page);
    }

    @Override
    public void upload(String receivedStartTime, String receivedEndTime, MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName.lastIndexOf(".") != -1) {
            String suffix = fileName.substring(fileName.lastIndexOf(".") + 1);
            if (!(suffix.equalsIgnoreCase("xls") || suffix.equalsIgnoreCase("xlsx"))) {
                throw new BaseServiceException(ExceptionEnum.FILE_SUFFIX_ERROR);
            }
        }
        try {
            if (!ExcelUtils.checkTableHead(file.getInputStream(), UploadPayRecordApproveVo.class)) {
                throw new BaseServiceException(ExceptionEnum.EXCEL_TITLE_ERROR);
            }
            /** 读取excel*/
            final List<UploadPayRecordApproveVo> beanList  = ExcelUtils.readExcel(file.getInputStream(), UploadPayRecordApproveVo.class, 1);
            if (!CollectionUtils.isEmpty(beanList)) {
                ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
                executor.submit(() -> {
                    PayRecordApproval payRecordApproval = new PayRecordApproval();
                    payRecordApproval.setFileName(fileName);
                    payRecordApproval.setMatchStatus(BaseConstant.MATCH_STATUS_DEALING);
                    payRecordApproval.setReceivedStartTime(DateUtils.strToDate(receivedStartTime, DateUtils.DATE_FORMAT));
                    payRecordApproval.setReceivedStartTime(DateUtils.strToDate(receivedEndTime, DateUtils.DATE_FORMAT));
                    payRecordApproval.setMatchSuccessCount(0);
                    payRecordApproval.setMatchFailCount(0);
                    payRecordApproval.setUploadTime(new Date());
                    payRecordApproval.setUploader(request.getHeader("userId"));
                    payRecordApprovalMapper.insert(payRecordApproval);
                    redisUtils.set(RedisKeyConstant.CUST_PAY_RECORD_APPROVE_SUCCESS_COUNT_KEY.concat(String.valueOf(payRecordApproval.getId())), "0");
                    redisUtils.set(RedisKeyConstant.CUST_PAY_RECORD_APPROVE_FAIL_COUNT_KEY.concat(String.valueOf(payRecordApproval.getId())), "0");

                    for (UploadPayRecordApproveVo uploadPayRecord : beanList) {

                        Map<String, Object> paramMap = new HashMap<>();
                        paramMap.put("payAcctName", uploadPayRecord.getPayAcctName());
                        paramMap.put("payAcctNo", uploadPayRecord.getPayAcctNo());
                        paramMap.put("collectAcctName", uploadPayRecord.getCollectAcctName());
                        paramMap.put("collectAcctNo", uploadPayRecord.getCollectAcctNo());
                        paramMap.put("payAmount", uploadPayRecord.getPayAmount());
                        paramMap.put("receivedTime", uploadPayRecord.getReceivedTime());
                        List<CustomerPayRecord> customerPayRecordList = customerPayRecordMapper.queryPayRecord(paramMap);
                        if (!CollectionUtils.isEmpty(customerPayRecordList)) {
                            //匹配成功
                            customerPayRecordMapper.updateApproveStatus(customerPayRecordList.get(0).getId());
                            redisUtils.incr(RedisKeyConstant.CUST_PAY_RECORD_APPROVE_SUCCESS_COUNT_KEY.concat(String.valueOf(payRecordApproval.getId())));
                        } else {
                            //匹配失败
                            redisUtils.incr(RedisKeyConstant.CUST_PAY_RECORD_APPROVE_FAIL_COUNT_KEY.concat(String.valueOf(payRecordApproval.getId())));
                            ApprovalMatchFailRecord approvalMatchFailRecord = new ApprovalMatchFailRecord();
                            approvalMatchFailRecord.setPayAcctName(uploadPayRecord.getPayAcctName());
                            approvalMatchFailRecord.setPayAcctNo(uploadPayRecord.getPayAcctNo());
                            approvalMatchFailRecord.setCollectAcctName(uploadPayRecord.getCollectAcctName());
                            approvalMatchFailRecord.setCollectAcctNo(uploadPayRecord.getCollectAcctNo());
                            approvalMatchFailRecord.setPayAmount(uploadPayRecord.getPayAmount());
                            approvalMatchFailRecord.setReceivedTime(uploadPayRecord.getReceivedTime());
                            approvalMatchFailRecord.setApprovalId(payRecordApproval.getId());
                            approvalMatchFailRecord.setCreateBy(request.getHeader("userId"));
                            approvalMatchFailRecordService.add(approvalMatchFailRecord);
                        }
                    }


                    String scount = redisUtils.get(RedisKeyConstant.CUST_PAY_RECORD_APPROVE_SUCCESS_COUNT_KEY.concat(String.valueOf(payRecordApproval.getId())));
                    String fcount = redisUtils.get(RedisKeyConstant.CUST_PAY_RECORD_APPROVE_FAIL_COUNT_KEY.concat(String.valueOf(payRecordApproval.getId())));
                    PayRecordApproval payRecord = new PayRecordApproval();
                    payRecord.setId(payRecordApproval.getId());
                    payRecord.setMatchStatus(BaseConstant.MATCH_STATUS_COMPLETED);
                    payRecord.setMatchFailCount(Integer.parseInt(fcount));
                    payRecord.setMatchSuccessCount(Integer.parseInt(scount));
                    payRecordApprovalMapper.updateById(payRecord);
                });
            } else {
                log.error("打款审批文件是空文件！");
                throw new BaseServiceException(ExceptionEnum.FILE_EMPTY_ERROR);
            }

        } catch (BaseServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("上传打款审核文件异常！，异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Page<QueryApprovalFaillListRespVo> queryFailList(Integer pageIndex, Integer pageSize, Long approveId) {
        return approvalMatchFailRecordService.queryList(pageIndex, pageSize, approveId);
    }
}

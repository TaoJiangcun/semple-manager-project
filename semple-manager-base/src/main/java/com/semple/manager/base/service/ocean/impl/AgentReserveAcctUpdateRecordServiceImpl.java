package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AgentReserveAcct;
import com.semple.manager.base.bean.ocean.AgentReserveAcctUpdateRecord;
import com.semple.manager.base.bean.ocean.AgentReserveUpdateFile;
import com.semple.manager.base.bean.ocean.CustomerReserveUpdateFile;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentReserveAcctMapper;
import com.semple.manager.base.mapper.ocean.AgentReserveAcctUpdateRecordMapper;
import com.semple.manager.base.mapper.ocean.AgentReserveUpdateFileMapper;
import com.semple.manager.base.service.ocean.AgentReserveAcctCalculateService;
import com.semple.manager.base.service.ocean.AgentReserveAcctUpdateRecordService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddAgentReservUpdateRecordReqVo;
import com.semple.manager.base.vo.resp.AgentReserveUpdateRecordRespVo;
import com.semple.manager.base.vo.resp.CustomerReserveUpdateRecordRespVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveUpdateRecordRespVo;
import com.semple.manager.base.vo.resp.QueryCustReserveUpdateRecordRespVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@Service
@Slf4j
public class AgentReserveAcctUpdateRecordServiceImpl extends ServiceImpl<AgentReserveAcctUpdateRecordMapper, AgentReserveAcctUpdateRecord> implements AgentReserveAcctUpdateRecordService {


    @Autowired
    private AgentReserveAcctMapper agentReserveAcctMapper;


    @Autowired
    private AgentReserveUpdateFileMapper agentReserveUpdateFileMapper;


    @Autowired
    private AgentReserveAcctCalculateService agentReserveAcctCalculateService;


    @Autowired(required = true)
    private HttpServletRequest request;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer add(AddAgentReservUpdateRecordReqVo reqVo) {
        LambdaQueryWrapper<AgentReserveAcct> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(AgentReserveAcct::getAgentId, reqVo.getAgentId());
        queryWrapper.eq(AgentReserveAcct::getDeleted, BaseConstant.ENABLE);
        List<AgentReserveAcct> agentReserveAccts =agentReserveAcctMapper.selectList(queryWrapper);
        if(CollectionUtils.isEmpty(agentReserveAccts)){
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"所属代理商不存在备款账户");
        }
        try {
            AgentReserveAcct agentReserveAcct = agentReserveAccts.get(0);
            AgentReserveAcctUpdateRecord agentReserveAcctUpdateRecord = new AgentReserveAcctUpdateRecord();
            agentReserveAcctUpdateRecord.setAgentId(reqVo.getAgentId());
            agentReserveAcctUpdateRecord.setReserveFundId(agentReserveAcct.getId());
            agentReserveAcctUpdateRecord.setAmount(reqVo.getAmount());
            agentReserveAcctUpdateRecord.setOptType(reqVo.getOptType());
            agentReserveAcctUpdateRecord.setReason(reqVo.getReason());
            agentReserveAcctUpdateRecord.setCreateBy(request.getHeader("userId"));
            agentReserveAcctUpdateRecord.setCreateTime(new Date());
            this.baseMapper.insert(agentReserveAcctUpdateRecord);
            if (!CollectionUtils.isEmpty(reqVo.getFileList())) {
                List<AgentReserveUpdateFile> fileList = new ArrayList<>();
                for (String fileUrl : reqVo.getFileList()) {
                    AgentReserveUpdateFile agentReserveUpdateFile = new AgentReserveUpdateFile();
                    agentReserveUpdateFile.setUpdateRecordId(agentReserveAcctUpdateRecord.getId());
                    agentReserveUpdateFile.setFileUrl(fileUrl);
                    agentReserveUpdateFile.setDeleted(1);
                    agentReserveUpdateFile.setCreateBy(request.getHeader("userId"));
                    agentReserveUpdateFile.setCreateTime(new Date());
                    fileList.add(agentReserveUpdateFile);
                }
                agentReserveUpdateFileMapper.insert(fileList);
            }
            if (reqVo.getOptType() == 1) {
                //加款
                agentReserveAcctCalculateService.incrTotalAmount(agentReserveAcct.getId(), reqVo.getAmount(), agentReserveAcctUpdateRecord.getId(), ReserveTranType.MANUAL_INCRE.getCode(),null);
            } else if (reqVo.getOptType() == 2) {
                //减款
                agentReserveAcctCalculateService.reduceTotalAmount(agentReserveAcct.getId(), reqVo.getAmount(), agentReserveAcctUpdateRecord.getId(), ReserveTranType.MANUAL_REDUCE.getCode(),null);
            }
        }catch (Exception e){
            log.error("代理商资金调整加/减款异常，异常信息：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"操作失败");
        }
        return 1;
    }

    @Override
    public QueryAgentReserveUpdateRecordRespVo queryList(Integer pageIndex, Integer pageSize, Long agentId, Integer optType,String id,Long corporateId) {
        Page page = new Page<>(pageIndex, pageSize);
        Page<AgentReserveUpdateRecordRespVo> agentReserveUpdateRecordRespVoPage = this.baseMapper.queryList(page, agentId, optType,id, corporateId);
        agentReserveUpdateRecordRespVoPage.getRecords().forEach(x -> {
            LambdaQueryWrapper<AgentReserveUpdateFile> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(AgentReserveUpdateFile::getUpdateRecordId, x.getId());
            List<AgentReserveUpdateFile> reserveFileList = agentReserveUpdateFileMapper.selectList(queryWrapper);
            List<String> fileList = reserveFileList.stream().map(AgentReserveUpdateFile::getFileUrl).collect(Collectors.toList());
            x.setFileList(fileList);
        });
        QueryAgentReserveUpdateRecordRespVo queryAgentReserveUpdateRecordRespVo = new QueryAgentReserveUpdateRecordRespVo();
        queryAgentReserveUpdateRecordRespVo.setPage(agentReserveUpdateRecordRespVoPage);
        queryAgentReserveUpdateRecordRespVo.setTotalIncreAmount(this.baseMapper.getIncrTotalAmount(agentId, optType, corporateId));
        queryAgentReserveUpdateRecordRespVo.setTotalReduceAmount(this.baseMapper.getReduceTotalAmount(agentId, optType, corporateId));
        return queryAgentReserveUpdateRecordRespVo;
    }
}

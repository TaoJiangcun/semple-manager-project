package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AdvancesApproval;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.AgentReserveAcct;
import com.semple.manager.base.bean.ocean.AgentReserveAcctTranDetail;
import com.semple.manager.base.bean.ocean.CustomerPayAcct;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.bean.ocean.CustomerReserveAcctTranDetail;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.enums.AdvancesStatusEnum;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.AgentReserveAcctMapper;
import com.semple.manager.base.mapper.ocean.AgentReserveAcctTranDetailMapper;
import com.semple.manager.base.service.ocean.AgentReserveAcctService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddAgentReserveAcctReqVo;
import com.semple.manager.base.vo.req.QueryAgentReserveAcctTranDetailReqVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveAcctListRespVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveAcctTranDetailRespVo;
import com.semple.manager.utils.util.DateUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Objects;


@Service
@Slf4j
public class AgentReserveAcctServiceImpl extends ServiceImpl<AgentReserveAcctMapper, AgentReserveAcct> implements AgentReserveAcctService {


    @Autowired(required = false)
    private HttpServletRequest request;


    @Autowired
    private AgentReserveAcctTranDetailMapper agentReserveAcctTranDetailMapper;

    @Autowired
    private AgentInfoMapper agentInfoMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addCustomerReserveAcct(AddAgentReserveAcctReqVo reqVo) {
        //公司维度校验：代理商必须存在且归属于当前公司，避免跨公司串数据
        if (reqVo.getCorporateId() == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "公司id不能为空");
        }
        AgentInfo agentInfo = agentInfoMapper.selectById(reqVo.getAgentId());
        if (agentInfo == null || !Objects.equals(agentInfo.getCorporateId(), reqVo.getCorporateId())) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "代理商不存在或不属于当前公司");
        }

        AgentReserveAcct agentReserveAcct = new AgentReserveAcct();
        agentReserveAcct.setAgentId(reqVo.getAgentId());
        agentReserveAcct.setName(reqVo.getName());
        LambdaQueryWrapper<AgentReserveAcct> agentQueryWrapper = new LambdaQueryWrapper();
        agentQueryWrapper.eq(AgentReserveAcct::getAgentId, reqVo.getAgentId());
        agentQueryWrapper.eq(AgentReserveAcct::getDeleted, BaseConstant.ENABLE);
        if (this.baseMapper.selectCount(agentQueryWrapper) > 0){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "代理商已存在资金账户");
        }
        //名称唯一校验限定在当前公司范围内，不能跨公司互相占用
        if (this.baseMapper.countByNameAndCorporateId(reqVo.getName(), reqVo.getCorporateId()) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "资金账户名称已存在");
        }
        agentReserveAcct.setReserveAmount(BigDecimal.ZERO);
        agentReserveAcct.setCreateBy(request.getHeader("userId"));
        try {
            this.baseMapper.insert(agentReserveAcct);
            AgentReserveAcctTranDetail agentReserveAcctTranDetail = new AgentReserveAcctTranDetail();
            agentReserveAcctTranDetail.setReserveFundId(agentReserveAcct.getId());
            agentReserveAcctTranDetail.setTranAmount(BigDecimal.ZERO);
            agentReserveAcctTranDetail.setTotalAmount(BigDecimal.ZERO);
            agentReserveAcctTranDetail.setTranType(ReserveTranType.INIT.getCode());
            agentReserveAcctTranDetail.setCreateBy(request.getHeader("userId"));
            return agentReserveAcctTranDetailMapper.insert(agentReserveAcctTranDetail);
        } catch (Exception e) {
            log.error("添加客户备款异常，异常信息：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Boolean remove(String id, Long corporateId) {
        AgentReserveAcct agentReserveAcct = baseMapper.selectById(id);
        if (agentReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "资金账户不存在");
        }
        //公司维度校验：账户所属代理商必须归属当前公司，避免跨公司删数据
        AgentInfo agentInfo = agentInfoMapper.selectById(agentReserveAcct.getAgentId());
        if (agentInfo == null || !Objects.equals(agentInfo.getCorporateId(), corporateId)) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "无权操作该资金账户");
        }
        //判断资金账户余额是否是0
        if (agentReserveAcct.getReserveAmount() == null
                || agentReserveAcct.getReserveAmount().compareTo(BigDecimal.ZERO) != 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "请确保该资金账户余额为0");
        }
        return baseMapper.deleteById(id) > 0;
    }

    @Override
    public Page<QueryAgentReserveAcctListRespVo> queryList(Long corporateId, Integer pageIndex, Integer pageSize, Long agentId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        Page<QueryAgentReserveAcctListRespVo> listRespVoPage = this.baseMapper.queryList(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), corporateId, agentId);
        return listRespVoPage;
    }

    @Override
    public Page<QueryAgentReserveAcctTranDetailRespVo> queryTranDetailList(QueryAgentReserveAcctTranDetailReqVo reqVo) {
        //公司维度校验：备款账户必须归属当前公司，避免越权查到他司流水
        AgentReserveAcct acct = baseMapper.selectById(reqVo.getId());
        if (acct == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "资金账户不存在");
        }
        AgentInfo agentInfo = agentInfoMapper.selectById(acct.getAgentId());
        if (agentInfo == null || !Objects.equals(agentInfo.getCorporateId(), reqVo.getCorporateId())) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "无权查看该资金账户");
        }
        PageRequest pageRequest = PageUtil.buildPageRequest(reqVo.getPageIndex(), reqVo.getPageSize());
        QueryWrapper<AgentReserveAcctTranDetail> agentReserveAcctTranDetailQueryWrapper = new QueryWrapper();
        agentReserveAcctTranDetailQueryWrapper.eq("t.deleted", 1).eq("t.reserve_fund_id", reqVo.getId())
                .orderByDesc("t.create_time").orderByDesc("t.id");
        if (StringUtils.hasLength(reqVo.getTranType())) {
            agentReserveAcctTranDetailQueryWrapper.eq("t.tran_type", reqVo.getTranType());
        }
        if (reqVo.getStartTime() != null) {
            agentReserveAcctTranDetailQueryWrapper.ge("t.create_time", DateUtils.localDateTimeToDate(reqVo.getStartTime().atStartOfDay()));
        }
        if (reqVo.getEndTime() != null) {
            agentReserveAcctTranDetailQueryWrapper.lt("t.create_time", DateUtils.localDateTimeToDate(reqVo.getEndTime().atTime(LocalTime.MAX)));
        }
        return agentReserveAcctTranDetailMapper.queryList(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), agentReserveAcctTranDetailQueryWrapper);
    }
}

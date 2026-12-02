package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddOceanAcctApplyReqVo;
import com.semple.manager.base.vo.req.AdvAcctInfoReqVo;
import com.semple.manager.base.vo.req.OceanAcctApplyApprovalReqVo;
import com.semple.manager.base.vo.req.QueryOceanAcctApplyReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.feign.out.OceanAdFeignService;
import com.semple.manager.feign.out.OceanQianchuanFeignService;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName OceanAcctApplyServiceImpl
 * @Description 巨量引擎开户申请service
 * @Author aofaming
 * @Date 2024/6/28 15:45
 * @Version 1.0
 */
@Service
@Slf4j
public class OceanAcctApplyServiceImpl extends ServiceImpl<OceanAcctApplyMapper, OceanAcctApply> implements OceanAcctApplyService {


    @Autowired
    private OceanAcctApplyMapper oceanAcctApplyMapper;

    @Autowired(required = false)
    private HttpServletRequest request;

    @Autowired
    private OceanAcctApplyFilesMapper oceanAcctApplyFilesMapper;

    @Autowired
    private OceanAdFeignService oceanAdFeignService;

    @Autowired
    private OceanQianchuanFeignService oceanQianchuanFeignService;

    @Autowired
    private AcctTypeClassInfoMapper acctTypeClassInfoMapper;

    @Autowired
    private OneStopAuthInfoService oneStopAuthInfoService;

    @Autowired
    private AdvertiserAcctInfoService advertiserAcctInfoService;

    @Autowired
    private OceanIndustryInfoMapper oceanIndustryInfoMapper;


    @Autowired
    private ApplyAdvertiserMapper applyAdvertiserMapper;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private MessageGroupInfoService messageGroupInfoService;

    @Autowired
    private FeiShuImFeignService feiShuImFeignService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private CustomerInfoMapper customerInfoMapper;

    @Autowired
    private AgentInfoMapper agentInfoMapper;

    @Autowired
    private SystemTagInfoMapper systemTagInfoMapper;

    @Autowired
    private AgentConfigInfoService agentConfigInfoService;

    @Autowired
    private AgentInfoService agentInfoService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int add(AddOceanAcctApplyReqVo reqVo) {
        //账户分类id
        Long corporateId = Long.parseLong(request.getHeader("corporateId"));
        String userId = request.getHeader("userId");
        Long acctTypeId = reqVo.getAcctTypeId();
        AcctTypeClassInfo acctTypeClass = acctTypeClassInfoMapper.queryByAcctTypeId(acctTypeId);
        if (acctTypeClass != null) {
            if (acctTypeClass.getAcctTypeClassName().equals("巨量千川") || acctTypeClass.getAcctTypeClassName().equals("本地推")) {
                if (StringUtils.isBlank(reqVo.getShopId())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "店铺ID必填！");
                }
                if (StringUtils.isBlank(reqVo.getShopName())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "店铺名称必填！");
                }
            } else if (acctTypeClass.getAcctTypeClassName().equals("巨量星图")) {

                if (StringUtils.isBlank(reqVo.getPublicValidateMethod())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公验证方式必填！");
                }
                if (StringUtils.isBlank(reqVo.getAcctIndustry())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开户行业必填！");
                }
                if (StringUtils.isBlank(reqVo.getPutContent())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "投放内容必填！");
                }

                if (CollectionUtils.isEmpty(reqVo.getAcctInfo())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开户信息必填！");
                }

                if (CollectionUtils.isEmpty(reqVo.getIndustryQualification())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "行业资质必填！");
                }

            } else if (acctTypeClass.getAcctTypeClassName().equals("信息流") || acctTypeClass.getAcctTypeClassName().equals("巨量广告")) {
                if (StringUtils.isBlank(reqVo.getPublicValidateMethod())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公验证方式必填！");
                }
                if (StringUtils.isBlank(reqVo.getAcctSubject())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开户主体必填！");
                }
                if (StringUtils.isBlank(reqVo.getAcctIndustry())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开户行业必填！");
                }
                if (StringUtils.isBlank(reqVo.getPutContent())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "投放内容必填！");
                }
                if (StringUtils.isBlank(reqVo.getLegalPersonPhone())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "法人电话必填！");
                }

                if (CollectionUtils.isEmpty(reqVo.getAcctInfo())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开户信息必填！");
                }

                if (CollectionUtils.isEmpty(reqVo.getIndustryQualification())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "行业资质必填！");
                }
            }
        } else {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户分类错误！");
        }
        //通过平台名称查询平台
        try {
            OceanAcctApply oceanAcctApply = new OceanAcctApply();
            oceanAcctApply.setCustId(reqVo.getCustId());
            oceanAcctApply.setMediumId(reqVo.getMediumId());
            oceanAcctApply.setAgentId(reqVo.getAgentId());
            oceanAcctApply.setAcctTypeId(reqVo.getAcctTypeId());
            oceanAcctApply.setSystemTagId(reqVo.getSystemTagId());
            oceanAcctApply.setShopId(reqVo.getShopId());
            oceanAcctApply.setShopName(reqVo.getShopName());
            oceanAcctApply.setRemark(reqVo.getRemark());
            oceanAcctApply.setPublicValidateMethod(reqVo.getPublicValidateMethod());
            oceanAcctApply.setAcctIndustry(reqVo.getAcctIndustry());
            oceanAcctApply.setPutContent(reqVo.getPutContent());
            oceanAcctApply.setAcctSubject(reqVo.getAcctSubject());
            oceanAcctApply.setLegalPersonPhone(reqVo.getLegalPersonPhone());
            oceanAcctApply.setAcctEmail(reqVo.getAcctEmail());
            oceanAcctApply.setApprovalStatus(BaseConstant.APPROVAL_STATUS_PENDING);
            oceanAcctApply.setCreateBy(request.getHeader("userId"));
            oceanAcctApplyMapper.insert(oceanAcctApply);
            List<OceanAcctApplyFiles> fileList = new ArrayList<>();
            if (!CollectionUtils.isEmpty(reqVo.getAcctInfo())) {
                for (String url : reqVo.getAcctInfo()) {
                    OceanAcctApplyFiles oceanAcctApplyFiles = new OceanAcctApplyFiles();
                    oceanAcctApplyFiles.setApplyId(oceanAcctApply.getId());
                    oceanAcctApplyFiles.setType("1");
                    oceanAcctApplyFiles.setFileUrl(url);
                    fileList.add(oceanAcctApplyFiles);
                }
            }
            if (!CollectionUtils.isEmpty(reqVo.getIndustryQualification())) {
                for (String url : reqVo.getIndustryQualification()) {
                    OceanAcctApplyFiles oceanAcctApplyFiles = new OceanAcctApplyFiles();
                    oceanAcctApplyFiles.setApplyId(oceanAcctApply.getId());
                    oceanAcctApplyFiles.setType("2");
                    oceanAcctApplyFiles.setFileUrl(url);
                    fileList.add(oceanAcctApplyFiles);
                }
            }
            if (!CollectionUtils.isEmpty(fileList)) {
                oceanAcctApplyFilesMapper.batchInsert(fileList);
            }


            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                String title = "开户申请提醒";

                QueryWrapper userQueryWrapper = new QueryWrapper();
                userQueryWrapper.eq("id", userId);
                SysUser sysUser = sysUserMapper.selectOne(userQueryWrapper);

                CustomerInfo cust = customerInfoMapper.selectById(reqVo.getCustId());

                QueryWrapper mediumQueryWrapper = new QueryWrapper();
                mediumQueryWrapper.eq("id", reqVo.getMediumId());
                SysUser medium = sysUserMapper.selectOne(mediumQueryWrapper);

                QueryWrapper agentQueryWrapper = new QueryWrapper();
                agentQueryWrapper.eq("id", reqVo.getAgentId());
                AgentInfo agentInfo = agentInfoMapper.selectOne(agentQueryWrapper);

                QueryWrapper systemTagQueryWrapper = new QueryWrapper();
                systemTagQueryWrapper.eq("id", reqVo.getSystemTagId());
                SystemTagInfo systemTagInfo = systemTagInfoMapper.selectOne(systemTagQueryWrapper);

                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append("申请人:").append(sysUser != null ? sysUser.getUserName() : "").append("\n");
                sbMsg.append("所属客户:").append(cust != null ? cust.getCustName() : "").append("\n");
                sbMsg.append("开户媒介:").append(medium != null ? medium.getUserName() : "").append("\n");
                sbMsg.append("开户代理商:").append(agentInfo != null ? agentInfo.getAgentName() : "").append("\n");
                sbMsg.append("账户分类:").append(acctTypeClass.getAcctTypeClassName()).append("\n");
                sbMsg.append("系统标签:").append(systemTagInfo != null ? systemTagInfo.getSystemTagName() : "").append("\n");
                sbMsg.append("请开完户后在后台系统进行审批").append("\n");
                MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporateId, "巨量开户提醒");

                if (messageGroupInfoRespVo != null) {
                    List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(reqVo.getAgentId(), "MANAGERDOMAIN");
                    if (!CollectionUtils.isEmpty(agentConfigInfo)) {
                        Result<Boolean> r = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, messageGroupInfoRespVo.getGroupId(), title, sbMsg.toString(), "去审批", agentConfigInfo.get(0).getConfig() + "/#/layout/huge", medium.getOpenUserId() + "", medium.getUserName(), true);
                        log.info("发送飞书消息结果{}", JsonUtils.toJson(r));
                    }
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        } catch (Exception e) {
            log.error("添加巨量开户申请异常,异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        return 0;
    }

    @Override
    public int updateOceanAcctApply(OceanAcctApply oceanAcctApply) {
        return oceanAcctApplyMapper.updateById(oceanAcctApply);
    }

    @Override
    public int deleteById(Long id) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", id);
        OceanAcctApply apply = oceanAcctApplyMapper.selectOne(queryWrapper);
        if (apply.getApprovalStatus().equals(BaseConstant.APPROVAL_STATUS_PENDING)) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "待审批状态不允许删除！");
        }
        OceanAcctApply oceanAcctApply = new OceanAcctApply();
        oceanAcctApply.setId(id);
        return oceanAcctApplyMapper.deleteById(oceanAcctApply);
    }

    @Override
    public Page<QueryOceanAcctApplyRespVo> queryList(QueryOceanAcctApplyReqVo reqVo) {
        List<Long> agentIds = agentInfoService.queryAgentIdByCorporateIdAndPlatform(Long.valueOf(request.getHeader("corporateId")), null);
        reqVo.setAgents(agentIds);
        Page<QueryOceanAcctApplyReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        return oceanAcctApplyMapper.queryList(page, reqVo);
    }

    @Override
    public GetOceanApplyRespVo queryById(Long id) {
        GetOceanApplyRespVo getOceanApplyRespVo = oceanAcctApplyMapper.queryById(id);
        List<String> acctInfo = oceanAcctApplyFilesMapper.queryAcctApplyFiles(id, "1");
        List<String> industryQualification = oceanAcctApplyFilesMapper.queryAcctApplyFiles(id, "2");
        if (getOceanApplyRespVo != null) {
            getOceanApplyRespVo.setAcctInfo(acctInfo);
            getOceanApplyRespVo.setIndustryQualification(industryQualification);
        }
        return getOceanApplyRespVo;
    }

    @Override
    public GetAdvInfoRespVo getAcctIndustry(Long id, Long advertiserId) {
        GetAdvInfoRespVo getAdvInfoRespVo = new GetAdvInfoRespVo();
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", id);
        OceanAcctApply apply = oceanAcctApplyMapper.selectOne(queryWrapper);
        AcctTypeClassInfo acctTypeClass = acctTypeClassInfoMapper.queryByAcctTypeId(apply.getAcctTypeId());
        if (acctTypeClass != null) {
            if (acctTypeClass.getAcctTypeClassName().equals("巨量千川")) {
                List<OneStopAuthInfoRespVo> authInfoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(apply.getAgentId(), BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN);
                if (!CollectionUtils.isEmpty(authInfoList)) {
                    String accountOwner = authInfoList.get(0).getAccountOwnerId();
                    String accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, apply.getAgentId(), accountOwner);
                    String accessToken = null;
                    if (redisUtils.exists(accessTokenKey)) {
                        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
                    } else {
                        log.error("调用巨量查询广告主信息时，获取巨量千川token失败，key:{}", accessTokenKey);
                        throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_EXPIRE);
                    }
                    Result<GetAdvAcctInfoRespVo> advAcctResult = oceanQianchuanFeignService.getAccountInfo(accessToken, advertiserId);
                    if (advAcctResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        GetAdvAcctInfoRespVo getAdvAcctInfoRespVo = advAcctResult.getData();
                        if (getAdvAcctInfoRespVo.getCode() == 0) {
                            getAdvInfoRespVo = new GetAdvInfoRespVo();
                            getAdvInfoRespVo.setCompany(getAdvAcctInfoRespVo.getCompany());
                            getAdvInfoRespVo.setName(getAdvAcctInfoRespVo.getName());
                            getAdvInfoRespVo.setFirstIndustryName(getAdvAcctInfoRespVo.getFirstIndustryName());
                            getAdvInfoRespVo.setSecondIndustryName(getAdvAcctInfoRespVo.getSecondIndustryName());
                            //获取一二级行业id
                            OceanIndustryInfo firstIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getFirstIndustryName(), 0L);
                            if (firstIndustry != null) {
                                getAdvInfoRespVo.setFirstIndustryId(firstIndustry.getId());
                                OceanIndustryInfo secondIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getSecondIndustryName(), firstIndustry.getId());
                                if (secondIndustry != null) {
                                    getAdvInfoRespVo.setSecondIndustryId(secondIndustry.getId());
                                }
                            }
                            return getAdvInfoRespVo;
                        } else {
                            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), getAdvAcctInfoRespVo.getMessage());
                        }
                    } else {
                        log.error("调用外部服务获取巨量账户信息失败，code:{},msg", advAcctResult.getCode(), advAcctResult.getMsg());
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
                    }
                } else {
                    log.error("未获取到授权人，agenId:{},qianchuan", apply.getAgentId());
                }
            } else if (acctTypeClass.getAcctTypeClassName().equals("巨量广告") || acctTypeClass.getAcctTypeClassName().equals("信息流") || acctTypeClass.getAcctTypeClassName().equals("本地推")) {
                List<OneStopAuthInfoRespVo> authInfoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(apply.getAgentId(), BaseConstant.AGENT_TYPE_OCEAN_AD);
                if (!CollectionUtils.isEmpty(authInfoList)) {
                    String accountOwner = authInfoList.get(0).getAccountOwnerId();
                    String accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, apply.getAgentId(), accountOwner);
                    String accessToken = null;
                    if (redisUtils.exists(accessTokenKey)) {
                        accessToken = redisUtils.hget(accessTokenKey, "accessToken");
                    } else {
                        log.error("调用巨量查询广告主信息时，获取巨量广告token失败，key:{}", accessTokenKey);
                        throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_EXPIRE);
                    }
                    Result<GetAdvAcctInfoRespVo> advAcctResult = oceanAdFeignService.getAccountInfo(accessToken, advertiserId);
                    if (advAcctResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        GetAdvAcctInfoRespVo getAdvAcctInfoRespVo = advAcctResult.getData();
                        if (getAdvAcctInfoRespVo.getCode() == 0) {
                            getAdvInfoRespVo = new GetAdvInfoRespVo();
                            getAdvInfoRespVo.setCompany(getAdvAcctInfoRespVo.getCompany());
                            getAdvInfoRespVo.setName(getAdvAcctInfoRespVo.getName());
                            getAdvInfoRespVo.setFirstIndustryName(getAdvAcctInfoRespVo.getFirstIndustryName());
                            getAdvInfoRespVo.setSecondIndustryName(getAdvAcctInfoRespVo.getSecondIndustryName());
                            //获取一二级行业id
                            OceanIndustryInfo firstIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getFirstIndustryName(), 0L);
                            if (firstIndustry != null) {
                                getAdvInfoRespVo.setFirstIndustryId(firstIndustry.getId());
                                OceanIndustryInfo secondIndustry = oceanIndustryInfoMapper.queryIndustryInfo(getAdvAcctInfoRespVo.getSecondIndustryName(), firstIndustry.getId());
                                if (secondIndustry != null) {
                                    getAdvInfoRespVo.setSecondIndustryId(secondIndustry.getId());
                                }
                            }
                            return getAdvInfoRespVo;
                        } else {
                            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), getAdvAcctInfoRespVo.getMessage());
                        }
                    } else {
                        log.error("调用外部服务获取巨量账户信息失败，code:{},msg", advAcctResult.getCode(), advAcctResult.getMsg());
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
                    }
                } else {
                    log.error("未获取到授权人，agenId:{},qianchuan", apply.getAgentId());
                }
            }
        } else {
            log.error("未获取到账户类型，id:{}", id);
        }
        return getAdvInfoRespVo;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitApproval(OceanAcctApplyApprovalReqVo reqVo) {
        Long corporateId = Long.parseLong(request.getHeader("corporateId"));
        //判断是否为待审批状态
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", reqVo.getId());
        OceanAcctApply apply = oceanAcctApplyMapper.selectOne(queryWrapper);
        if (apply == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "申请id不存在");
        }
        if (!apply.getApprovalStatus().equals(BaseConstant.APPROVAL_STATUS_PENDING)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "审批状态不为待审批状态");
        }
        if (reqVo.getApprovalStatus().equals(BaseConstant.APPROVAL_STATUS_REFUSE)) {
            OceanAcctApply oceanAcctApply = new OceanAcctApply();
            oceanAcctApply.setId(reqVo.getId());
            oceanAcctApply.setApprovaler(request.getHeader("userId"));
            oceanAcctApply.setApprovalStatus(reqVo.getApprovalStatus());
            oceanAcctApply.setUpdateBy(request.getHeader("userId"));
            oceanAcctApplyMapper.updateById(oceanAcctApply);
            log.info("更新状态成功");
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                QueryWrapper userQueryWrapper = new QueryWrapper();
                userQueryWrapper.eq("id", apply.getCreateBy());
                SysUser sysUser = sysUserMapper.selectOne(userQueryWrapper);

                if (sysUser != null) {
                    log.info("用户不为空");
                    CustomerInfo cust = customerInfoMapper.selectById(apply.getCustId());

                    QueryWrapper mediumQueryWrapper = new QueryWrapper();
                    mediumQueryWrapper.eq("id", apply.getMediumId());
                    SysUser medium = sysUserMapper.selectOne(mediumQueryWrapper);

                    QueryWrapper agentQueryWrapper = new QueryWrapper();
                    agentQueryWrapper.eq("id", apply.getAgentId());
                    AgentInfo agentInfo = agentInfoMapper.selectOne(agentQueryWrapper);

                    QueryWrapper systemTagQueryWrapper = new QueryWrapper();
                    systemTagQueryWrapper.eq("id", apply.getSystemTagId());
                    SystemTagInfo systemTagInfo = systemTagInfoMapper.selectOne(systemTagQueryWrapper);

                    AcctTypeClassInfo acctTypeClass = acctTypeClassInfoMapper.queryByAcctTypeId(apply.getAcctTypeId());

                    log.info("开始发送飞书消息");
                    String title = "你的【开户申请】已拒绝";
                    StringBuilder sbMsg = new StringBuilder();
                    sbMsg.append("所属客户：").append(cust != null ? cust.getCustName() : "").append("\n");
                    sbMsg.append("开户媒介：").append(medium != null ? medium.getUserName() : "").append("\n");
                    sbMsg.append("开户代理商：").append(agentInfo != null ? agentInfo.getAgentName() : "").append("\n");
                    sbMsg.append("账户分类：").append(acctTypeClass != null ? acctTypeClass.getAcctTypeClassName() : "").append("\n");
                    sbMsg.append("系统标签：").append(systemTagInfo != null ? systemTagInfo.getSystemTagName() : "").append("\n");
                    List<AgentConfigInfoRespVo> agentConfigInfo =agentConfigInfoService.findList(agentInfo.getId(),"MANAGERDOMAIN");
                    if(!CollectionUtils.isEmpty(agentConfigInfo)) {
                        Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), title, sbMsg.toString(), "查看详情", agentConfigInfo.get(0).getConfig() + "/#/layout/huge", false);
                        log.info("发送飞书结果：{}",JsonUtils.toJson(feishuResult));
                    }

                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
            return;
        } else if (reqVo.getApprovalStatus().equals(BaseConstant.APPROVAL_STATUS_PASS)) {
            if (CollectionUtils.isEmpty(reqVo.getAdvList())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户为空");
            }
            List<Long> advIds = new ArrayList<>();
            //验证集合参数是否输入
            for (AdvAcctInfoReqVo req : reqVo.getAdvList()) {
                if (req.getAdvertiserId() == null) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id必填");
                }
                if (StringUtils.isBlank(req.getFirstIndustryName())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一级行业必填");
                }
                if (StringUtils.isBlank(req.getSecondIndustryName())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "二级行业必填");
                }
                advIds.add(req.getAdvertiserId());
            }
            //验证广告账户id是否存在
            if (advertiserAcctInfoService.queryAdvCount(advIds,corporateId) > 0) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id已存在");
            }
            try {
                OceanAcctApply oceanAcctApply = new OceanAcctApply();
                oceanAcctApply.setId(reqVo.getId());
                oceanAcctApply.setApprovaler(request.getHeader("userId"));
                oceanAcctApply.setApprovalStatus(reqVo.getApprovalStatus());
                oceanAcctApply.setUpdateBy(request.getHeader("userId"));
                oceanAcctApplyMapper.updateById(oceanAcctApply);
                String acctClassTypeCode = null;
                AcctTypeClassInfo acctTypeClass = acctTypeClassInfoMapper.queryByAcctTypeId(apply.getAcctTypeId());
                if (acctTypeClass != null) {
                    if (acctTypeClass.getAcctTypeClassName().equals("巨量千川")) {
                        acctClassTypeCode = BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
                    } else if (acctTypeClass.getAcctTypeClassName().equals("巨量广告") || acctTypeClass.getAcctTypeClassName().equals("信息流")) {
                        acctClassTypeCode = BaseConstant.AGENT_TYPE_OCEAN_AD;
                    }
                }
                List<AdvertiserAcctInfo> advList = new ArrayList<>(reqVo.getAdvList().size());
                List<ApplyAdvertiser> applyAdvList = new ArrayList<>(reqVo.getAdvList().size());
                for (AdvAcctInfoReqVo req : reqVo.getAdvList()) {
                    ApplyAdvertiser applyAdvertiser = new ApplyAdvertiser();
                    AdvertiserAcctInfo adv = new AdvertiserAcctInfo();
                    adv.setPlaftormId(GlobalConstant.PLATFORM_OCEAN_ID);
                    adv.setAdvertiserId(req.getAdvertiserId());
                    adv.setAdvertiserName(req.getName());
                    adv.setAdvertiserSubject(req.getCompany());
                    //获取一二级行业id
//                    OceanIndustryInfo firstIndustry = oceanIndustryInfoMapper.queryIndustryInfo(req.getFirstIndustryName(), 0L);
//                    if (firstIndustry != null) {
//                        adv.setFirstIndustryId(firstIndustry.getId());
//                        OceanIndustryInfo secondIndustry = oceanIndustryInfoMapper.queryIndustryInfo(req.getSecondIndustryName(), firstIndustry.getId());
//                        if (secondIndustry != null) {
//                            adv.setSecondIndustryId(secondIndustry.getId());
//                        }
//                    }
                    if(!StringUtils.isEmpty(req.getFirstIndustryName())) {
                        adv.setFirstIndustryId(Long.parseLong(req.getFirstIndustryName()));
                    }
                    if(!StringUtils.isEmpty(req.getSecondIndustryName())) {
                        adv.setSecondIndustryId(Long.parseLong(req.getSecondIndustryName()));
                    }
                    adv.setCustId(apply.getCustId());
                    adv.setAcctTypeId(apply.getAcctTypeId());
                    adv.setDistributionModeId(req.getDistributionModeId());
                    adv.setAgentId(apply.getAgentId());
                    adv.setSystemTagId(apply.getSystemTagId());
                    adv.setAcctStatus(GlobalConstant.ACCT_STATUS_ENABLE);
                    adv.setCreateBy(request.getHeader("userId"));

                    applyAdvertiser.setAdvertiserId(req.getAdvertiserId());
                    applyAdvertiser.setApplyId(reqVo.getId());
                    advList.add(adv);
                    applyAdvList.add(applyAdvertiser);
                }
                applyAdvertiserMapper.batchInsert(applyAdvList);
                advertiserAcctInfoService.saveAdvAcct(advList);
                if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                    String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                    QueryWrapper userQueryWrapper = new QueryWrapper();
                    userQueryWrapper.eq("id", apply.getCreateBy());
                    SysUser sysUser = sysUserMapper.selectOne(userQueryWrapper);
                    if (sysUser != null) {
                        CustomerInfo cust = customerInfoMapper.selectById(apply.getCustId());
                        QueryWrapper mediumQueryWrapper = new QueryWrapper();
                        mediumQueryWrapper.eq("id", apply.getMediumId());
                        SysUser medium = sysUserMapper.selectOne(mediumQueryWrapper);

                        QueryWrapper agentQueryWrapper = new QueryWrapper();
                        agentQueryWrapper.eq("id", apply.getAgentId());
                        AgentInfo agentInfo = agentInfoMapper.selectOne(agentQueryWrapper);

                        QueryWrapper systemTagQueryWrapper = new QueryWrapper();
                        systemTagQueryWrapper.eq("id", apply.getSystemTagId());
                        SystemTagInfo systemTagInfo = systemTagInfoMapper.selectOne(systemTagQueryWrapper);


                        String title = "你的【开户申请】已通过";
                        StringBuilder sbMsg = new StringBuilder();
                        sbMsg.append("所属客户：").append(cust != null ? cust.getCustName() : "").append("\n");
                        sbMsg.append("开户媒介：").append(medium != null ? medium.getUserName() : "").append("\n");
                        sbMsg.append("开户代理商：").append(agentInfo != null ? agentInfo.getAgentName() : "").append("\n");
                        sbMsg.append("账户分类：").append(acctTypeClass != null ? acctTypeClass.getAcctTypeClassName() : "").append("\n");
                        sbMsg.append("系统标签：").append(systemTagInfo != null ? systemTagInfo.getSystemTagName() : "").append("\n");
                        List<AgentConfigInfoRespVo> agentConfigInfo =agentConfigInfoService.findList(agentInfo.getId(),"MANAGERDOMAIN");
                        if(!CollectionUtils.isEmpty(agentConfigInfo)) {
                            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), title, sbMsg.toString(), "查看详情", agentConfigInfo.get(0).getConfig() + "/#/layout/huge", false);
                        }
                    }
                } else {
                    log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
                }
            } catch (Exception e) {
                log.error("开户审批异常，异常信息：{}", ExceptionUtils.getThrowables(e));
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
            }
        }
    }
}

package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.CustomerGroupInfo;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CustomerGroupInfoMapper;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.WechatXbotMapper;
import com.semple.manager.base.service.ocean.CustomerGroupInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddCustomerGroupInfoReqVo;
import com.semple.manager.base.vo.resp.CustomerGroupInfoRespVo;
import com.semple.manager.base.vo.resp.GetCustGroupInfoRespVo;
import com.semple.manager.base.vo.resp.QueryWechatXbotRespVo;
import com.semple.manager.base.vo.resp.QueryXbotInfoRespVo;
import com.semple.manager.feign.out.WechatFeignService;
import com.semple.manager.out.vo.resp.WechatMsgRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import redis.clients.jedis.resps.Tuple;

import java.util.ArrayList;
import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className CustomerGroupInfoServiceImpl
 * @date 2024/6/28
 * @description 客户群信息
 */

@Service
@Slf4j
public class CustomerGroupInfoServiceImpl extends ServiceImpl<CustomerGroupInfoMapper, CustomerGroupInfo> implements CustomerGroupInfoService {
    @Autowired
    private CustomerGroupInfoMapper customerGroupInfoMapper;

    @Autowired
    private CustomerInfoMapper customerInfoMapper;


    @Autowired
    private WechatFeignService wechatFeignService;


    @Autowired
    private WechatXbotMapper wechatXbotMapper;


    @Autowired
    private RedisUtils redisUtils;

    @Override
    public boolean insert(AddCustomerGroupInfoReqVo addCustomerGroupInfoReqVo) {
        // 判断客户是否存在
        CustomerInfo customerInfo = customerInfoMapper.selectById(addCustomerGroupInfoReqVo.getCustId());
        if (customerInfo == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "无法绑定,系统未查询到此客户Id,请检查后再重新发起绑定");
        }
        // 判断客户代理商和群代理商是否一致
//        if (!customerInfo.getAgentId().equals(addCustomerGroupInfoReqVo.getAgentId())){
//            AgentInfo custAgentInfo = agentInfoMapper.selectById(customerInfo.getAgentId());
//            AgentInfo custGroupAgentInfo = agentInfoMapper.selectById(addCustomerGroupInfoReqVo.getAgentId());
//            String custGroupAgentName = "";
//            if (custGroupAgentInfo != null) {
//                custGroupAgentName = custGroupAgentInfo.getAgentName();
//            }
//            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "无法绑定，客户所属代理商和机器人代理商不一致\n客户代理商："+custAgentInfo.getAgentName()+"\n机器人代理商："+custGroupAgentName);
//        }
        // 判断客户是否绑定群
        LambdaQueryWrapper<CustomerGroupInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CustomerGroupInfo::getMessagePlatformCode, addCustomerGroupInfoReqVo.getMessagePlatformCode())
                .eq(CustomerGroupInfo::getCustId, addCustomerGroupInfoReqVo.getCustId())
                .eq(CustomerGroupInfo::getDeleted,1);
        CustomerGroupInfo customerGroupInfo1 = customerGroupInfoMapper.selectOne(queryWrapper);
        if (customerGroupInfo1 != null){
//            if (!customerGroupInfo1.getCustId().equals(addCustomerGroupInfoReqVo.getCustId())){
//                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "无法绑定，当前群聊已与其他客户进行绑定");
//            } else {
//                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前群聊已与当前客户绑定");
//            }
            CustomerGroupInfo customerGroupInfo = new CustomerGroupInfo();
            customerGroupInfo.setCustId(addCustomerGroupInfoReqVo.getCustId());
            customerGroupInfo.setMessagePlatformCode(addCustomerGroupInfoReqVo.getMessagePlatformCode());
            customerGroupInfo.setGroupId(addCustomerGroupInfoReqVo.getGroupId());
            if(!StringUtils.isEmpty(addCustomerGroupInfoReqVo.getGroupName())) {
                String groupName = addCustomerGroupInfoReqVo.getGroupName().replaceAll("[^\\u0000-\\uFFFF]", "");
                customerGroupInfo.setGroupName(groupName);
            }
            customerGroupInfo.setWechatUserId(addCustomerGroupInfoReqVo.getWechatUserId());
            customerGroupInfo.setGuid(addCustomerGroupInfoReqVo.getGuid());
            customerGroupInfo.setId(customerGroupInfo1.getId());
            customerGroupInfoMapper.delete(new LambdaQueryWrapper<CustomerGroupInfo>().eq(CustomerGroupInfo::getGroupId, addCustomerGroupInfoReqVo.getGroupId())
                    .ne(CustomerGroupInfo::getCustId, addCustomerGroupInfoReqVo.getCustId()));
            return customerGroupInfoMapper.updateById(customerGroupInfo) == 1;
        }else{
            CustomerGroupInfo customerGroupInfo = new CustomerGroupInfo();
            customerGroupInfo.setCustId(addCustomerGroupInfoReqVo.getCustId());
            customerGroupInfo.setMessagePlatformCode(addCustomerGroupInfoReqVo.getMessagePlatformCode());
            customerGroupInfo.setGroupId(addCustomerGroupInfoReqVo.getGroupId());
            customerGroupInfo.setGuid(addCustomerGroupInfoReqVo.getGuid());
            if(!StringUtils.isEmpty(addCustomerGroupInfoReqVo.getGroupName())) {
                String groupName = addCustomerGroupInfoReqVo.getGroupName().replaceAll("[^\\u0000-\\uFFFF]", "");
                customerGroupInfo.setGroupName(groupName);
            }
            customerGroupInfo.setWechatUserId(addCustomerGroupInfoReqVo.getWechatUserId());
            customerGroupInfoMapper.delete(new LambdaQueryWrapper<CustomerGroupInfo>().eq(CustomerGroupInfo::getGroupId, addCustomerGroupInfoReqVo.getGroupId())
                    .ne(CustomerGroupInfo::getCustId, addCustomerGroupInfoReqVo.getCustId()));
            return customerGroupInfoMapper.insert(customerGroupInfo) == 1;
        }
    }

    @Override
    public Result<String> updateGroupName(Long id, CustomerGroupInfo customerGroupInfo) {
        CustomerGroupInfo customerGroupInfo1 =  customerGroupInfoMapper.selectById(id);
        if (customerGroupInfo1 == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"群信息不存在，修改失败");
        }
        customerGroupInfo1.setGroupName(customerGroupInfo.getGroupName());
        if (customerGroupInfoMapper.updateById(customerGroupInfo1) != 1){
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新群名称成功");
    }


    @Override
    public Integer updateGroupName(Long id,String wechatUserId) {
        QueryXbotInfoRespVo queryXbotInfo =customerGroupInfoMapper.queryXbotInfo(id);
        if (queryXbotInfo != null) {
            Result<String> result = wechatFeignService.getRoomInfo(queryXbotInfo.getGroupId(), queryXbotInfo.getGuid(), queryXbotInfo.getIp());
            if(result.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                String groupName = result.getData();
                CustomerGroupInfo customerGroupInfo = new CustomerGroupInfo();
                customerGroupInfo.setId(id);
                customerGroupInfo.setGroupName(groupName);
                return customerGroupInfoMapper.updateById(customerGroupInfo);
            }
        }
        return 0;
    }

    @Override
    public boolean update(Long id, CustomerGroupInfo customerGroupInfo) {
        CustomerGroupInfo customerGroupInfo1 =  customerGroupInfoMapper.selectById(id);
        if (customerGroupInfo1 == null) {
            return false;
        }
        customerGroupInfo1.setMessagePlatformCode(customerGroupInfo.getMessagePlatformCode());
        customerGroupInfo1.setGroupId(customerGroupInfo.getGroupId());
        customerGroupInfo1.setGroupName(customerGroupInfo.getGroupName());
        customerGroupInfo1.setClientId(customerGroupInfo.getClientId());
        return customerGroupInfoMapper.updateById(customerGroupInfo1) == 1;
    }

    @Override
    public boolean delete(Long id) {
        CustomerGroupInfo customerGroupInfo1 =  customerGroupInfoMapper.selectById(id);
        if (customerGroupInfo1 == null) {
            return false;
        }
        return customerGroupInfoMapper.deleteById(customerGroupInfo1) == 1;
    }

    @Override
    public Page<CustomerGroupInfoRespVo> findAll(Integer pageIndex, Integer pageSize, String custId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<CustomerGroupInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1);
        if (StringUtils.hasLength(custId)){
            queryWrapper.eq("t.cust_id", custId);
        }
        return (Page<CustomerGroupInfoRespVo>) customerGroupInfoMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
    }

    @Override
    public List<CustomerGroupInfo> getCustGroup(String custId, String messagePlatformCode) {
        LambdaQueryWrapper<CustomerGroupInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CustomerGroupInfo::getMessagePlatformCode,messagePlatformCode);
        queryWrapper.eq(CustomerGroupInfo::getCustId,custId);
        return customerGroupInfoMapper.selectList(queryWrapper);
    }

    @Override
    public int unbind(String custId, String groupId) {
        if (StringUtils.isEmpty(custId) || StringUtils.isEmpty(groupId)){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR);
        }

        CustomerGroupInfo customerGroupInfo = customerGroupInfoMapper.selectOne(new LambdaQueryWrapper<CustomerGroupInfo>().eq(CustomerGroupInfo::getGroupId,groupId).eq(CustomerGroupInfo::getCustId,custId));
        customerGroupInfoMapper.deleteByCustIdAndGroupId(custId,groupId);
        CustomerInfo customerInfo = customerInfoMapper.selectById(custId);
        //退出企微群聊
        if (customerInfo != null&& customerGroupInfo!=null){
            QueryWechatXbotRespVo queryWechatXbotRespVo = wechatXbotMapper.getWechatXbotConfig(null, customerGroupInfo.getWechatUserId(),null);
            if (queryWechatXbotRespVo!=null) {
                wechatFeignService.exitRoom(groupId, queryWechatXbotRespVo.getGuid(), queryWechatXbotRespVo.getIp());
            }
        }
        return 1;
    }

    @Override
    public Page<WechatMsgRespVo> getMsgRecord(String custId, String sendTime, Integer pageIndex, Integer pageSize) {
        List<CustomerGroupInfo> custGroupInfos = getCustGroup(custId, "WECHAT_MESSAGE");
        if (CollectionUtils.isEmpty(custGroupInfos)) {
            return new Page<>();
        }
        CustomerGroupInfo custGroupInfo = custGroupInfos.get(0);
        double minScore = !StringUtils.isEmpty(sendTime) ? DateUtils.strToDateTime(sendTime, DateUtils.DATETIME_FORMAT).getTime()/1000 : Double.NEGATIVE_INFINITY;
        double maxScore = !StringUtils.isEmpty(sendTime) ? DateUtils.strToDateTime(sendTime, DateUtils.DATETIME_FORMAT).getTime()/1000 : Double.POSITIVE_INFINITY;
        String key = String.format(RedisKeyConstant.WECHAT_MSG_KEY, custGroupInfo.getGuid(), custGroupInfo.getGroupId());
        if (!redisUtils.exists(key)) {
            return new Page<>();
        }

        List<Tuple> tuples = redisUtils.zrevrangeByScoreWithScores(key, maxScore, minScore, (pageIndex-1)*pageSize, pageSize);
        List<WechatMsgRespVo> items = new ArrayList<>();
        for (Tuple tuple : tuples) {
            String id = tuple.getElement();
            String contentKey = String.format(RedisKeyConstant.WECHAT_MSG_CONTENT_KEY, id);
            WechatMsgRespVo obj = getObject(key, contentKey, id);
            if (obj != null) {
                items.add(obj);
            }
        }
        // 获取总数（指定时间范围内）
        long total = redisUtils.zcount(key, minScore, maxScore);
        // 计算总页数
        int totalPages = (int) Math.ceil((double) total / pageSize);
        Page<WechatMsgRespVo> page = new Page<>(pageIndex, pageSize, total);
        page.setRecords(items);
        return page;
    }

    /**
     * 获取单个对象
     */
    public WechatMsgRespVo getObject(String key, String contentKey, String id) {
        Object data = redisUtils.get(contentKey.getBytes());
        if (data == null) {
            // 检查是否在有序集合中（可能数据已过期）
            Double score = redisUtils.zscore(key, id);
            if (score == null) {
                return null;
            }
        }
        return (WechatMsgRespVo) data;
    }

    @Override
    public Boolean revokeMsg(String guid, String ip, String messageId, String conversationId) {
        Result<Boolean> result =wechatFeignService.revokeMsg(guid, ip, messageId, conversationId);
        if(result.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
            String contentKey = String.format(RedisKeyConstant.WECHAT_MSG_CONTENT_KEY, messageId);
            Object data = redisUtils.get(contentKey.getBytes());
            if (data != null&& result.getData()) {
                WechatMsgRespVo wechatMsgRespVo = (WechatMsgRespVo) data;
                wechatMsgRespVo.setStatus("1");
                redisUtils.setObj(contentKey, wechatMsgRespVo);
            }
            return result.getData();
        }else {
            return false;
        }
    }

    @Override
    public List<GetCustGroupInfoRespVo> getCustGroupInfo(String custId, String messagePlatformCode) {
        return this.baseMapper.getCustGroupInfo(custId,messagePlatformCode);
    }
}

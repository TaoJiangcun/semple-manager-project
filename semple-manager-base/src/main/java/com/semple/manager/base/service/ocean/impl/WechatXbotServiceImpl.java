package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.WechatXbot;
import com.semple.manager.base.bean.ocean.WechatXbotChangeFailRecord;
import com.semple.manager.base.bean.ocean.WechatXbotChangeRecord;
import com.semple.manager.base.bean.ocean.WechatXbotChangeSuccessRecord;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CustomerGroupInfoMapper;
import com.semple.manager.base.mapper.ocean.WechatXbotChangeFailRecordMapper;
import com.semple.manager.base.mapper.ocean.WechatXbotChangeRecordMapper;
import com.semple.manager.base.mapper.ocean.WechatXbotChangeSuccessRecordMapper;
import com.semple.manager.base.mapper.ocean.WechatXbotMapper;
import com.semple.manager.base.service.ocean.AgentConfigInfoService;
import com.semple.manager.base.service.ocean.WechatXbotService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddWechatXbotReqVo;
import com.semple.manager.base.vo.req.UpdateWechatXbotReqVo;
import com.semple.manager.base.vo.req.UpdateXbotRecordReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.feign.out.WechatFeignService;
import com.semple.manager.out.vo.req.UpdateXbotUserIdReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import com.semple.manager.utils.util.ThreadPoolUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;

@Service
@Slf4j
public class WechatXbotServiceImpl extends ServiceImpl<WechatXbotMapper, WechatXbot> implements WechatXbotService {


    @Autowired
    private AgentConfigInfoService agentConfigInfoService;


    @Autowired
    private WechatXbotMapper wechatXbotMapper;


    @Autowired
    private CustomerGroupInfoMapper customerGroupInfoMapper;


    @Autowired
    private WechatFeignService wechatFeignService;


    @Autowired
    private WechatXbotChangeRecordMapper wechatXbotChangeRecordMapper;


    @Autowired(required = false)
    private HttpServletRequest request;


    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private WechatXbotChangeSuccessRecordMapper wechatXbotChangeSuccessRecordMapper;



    @Autowired
    private WechatXbotChangeFailRecordMapper wechatXbotChangeFailRecordMapper;



    @Override
    public int add(AddWechatXbotReqVo reqVo) {
        WechatXbot wechatXbot = new WechatXbot();
        wechatXbot.setName(reqVo.getName());
        wechatXbot.setIp(reqVo.getIp());
        wechatXbot.setClientId(reqVo.getClientId());
        Long corporateId = Long.parseLong(request.getHeader("corporateId"));
        wechatXbot.setCorporateId(corporateId);
        List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(corporateId, "MANAGERDOMAIN");
        if (!CollectionUtils.isEmpty(agentConfigInfo)) {
            wechatXbot.setCallbackUrl(agentConfigInfo.get(0).getConfig() + "/out/wechat/messageCallback.do");
        }
        wechatXbot.setPort("8086");
        wechatXbot.setCreateBy(request.getHeader("userId"));
        wechatXbot.setCreateTime(new Date());
        QueryWechatXbotRespVo queryWechatXbotRespVo = wechatXbotMapper.getWechatXbotConfig(reqVo.getIp(), null, reqVo.getClientId());
        if (queryWechatXbotRespVo != null) {
            throw new BaseServiceException(ExceptionEnum.XBOT_EXIST_ERROR);
        }
        return wechatXbotMapper.insert(wechatXbot);
    }


    public Page<QueryWechatXbotRespVo> queryList(Long corporateId, Integer pageIndex, Integer pageSize) {
        Page page = new Page(pageIndex, pageSize);
        return wechatXbotMapper.queryList(page, corporateId);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer update(Long id, UpdateWechatXbotReqVo reqVo) {
        QueryWechatXbotRespVo wechatXbotRespVo = wechatXbotMapper.queryById(id);
        try {
            if (wechatXbotRespVo != null) {
                List<String> allGroupIds = new ArrayList<>();
                List<String> groupIds = customerGroupInfoMapper.findByWechatUserId(wechatXbotRespVo.getWechatUserId());
                allGroupIds.addAll(groupIds);
                //批量加入群聊
                if (!CollectionUtils.isEmpty(allGroupIds)) {
                    WechatXbotChangeRecord wechatXbotChangeRecord = new WechatXbotChangeRecord();
                    wechatXbotChangeRecord.setXbotId(id);
                    wechatXbotChangeRecord.setWechatUserName(wechatXbotRespVo.getWechatName());
                    wechatXbotChangeRecord.setWechatUserAvatar(wechatXbotRespVo.getWechatAvatar());
                    wechatXbotChangeRecord.setNewWechatUserId(reqVo.getNewWechatUserId());
                    wechatXbotChangeRecord.setNewWechatUserName(reqVo.getNewWechatUserName());
                    wechatXbotChangeRecord.setNewWechatUserAvatar(reqVo.getNewWechatUserAvatar());
                    wechatXbotChangeRecord.setWechatUserId(wechatXbotRespVo.getWechatUserId());
                    wechatXbotChangeRecord.setExecStatus(1);
                    wechatXbotChangeRecord.setName(wechatXbotRespVo.getName());
                    wechatXbotChangeRecord.setCreateBy(request.getHeader("userId"));
                    wechatXbotChangeRecord.setCreateTime(new Date());
                    wechatXbotChangeRecordMapper.insert(wechatXbotChangeRecord);
                    redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id), "1");
                    ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
                    executor.submit(() -> {
                        log.info("准备开始切换，{}",JsonUtils.toJson(allGroupIds));
                        UpdateXbotUserIdReqVo updateXbotUserIdReqVo = new UpdateXbotUserIdReqVo();
                        updateXbotUserIdReqVo.setRoomConversationIds(allGroupIds);
                        updateXbotUserIdReqVo.setUserId(reqVo.getNewWechatUserId());
                        updateXbotUserIdReqVo.setClientId(wechatXbotRespVo.getClientId());
                        updateXbotUserIdReqVo.setIp(wechatXbotRespVo.getIp());
                        updateXbotUserIdReqVo.setId(id);
                        updateXbotUserIdReqVo.setRecordId(wechatXbotChangeRecord.getId());
                        Result<Boolean> updateXbotResult = wechatFeignService.updateXbotUserId(updateXbotUserIdReqVo);
                        log.info("切换结果，{}",JsonUtils.toJson(updateXbotResult));
                        WechatXbotChangeRecord updateRecord = new WechatXbotChangeRecord();
                        if (updateXbotResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                            Integer failNum = 0;
                            if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,wechatXbotChangeRecord.getId()))) {
                                failNum = redisUtils.llen(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,wechatXbotChangeRecord.getId())).intValue();
                            }
                            if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,wechatXbotChangeRecord.getId()))) {
                                failNum += redisUtils.llen(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,wechatXbotChangeRecord.getId())).intValue();
                            }
                            Integer successNum = allGroupIds.size() - failNum;
                            updateRecord.setId(wechatXbotChangeRecord.getId());
                            updateRecord.setFailNum(failNum);
                            updateRecord.setSuccessNum(successNum);
                            if (failNum > 0 && successNum != allGroupIds.size()) {
                                updateRecord.setExecStatus(4);
                                redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id,wechatXbotChangeRecord.getId()), "4");
                            } else if (failNum > 0 && successNum == allGroupIds.size()) {
                                updateRecord.setExecStatus(2);
                                redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id,wechatXbotChangeRecord.getId()), "2");
                            } else if (failNum == 0 && successNum == allGroupIds.size()) {
                                updateRecord.setExecStatus(3);
                                redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id,wechatXbotChangeRecord.getId()), "3");
                                Result quitWechatResult =wechatFeignService.quitWechat(wechatXbotRespVo.getIp(),wechatXbotRespVo.getClientId());
                            } else {
                                updateRecord.setExecStatus(3);
                                redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id,wechatXbotChangeRecord.getId()), "3");
                            }
                            List<String> failInviteRoomIds = redisUtils.lrange(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,wechatXbotChangeRecord.getId()), 0, -1);
                            List<String> failExitRoomIds = redisUtils.lrange(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,wechatXbotChangeRecord.getId()), 0, -1);
                            List<WechatXbotChangeFailRecord> failRecordList = new ArrayList<>();
                            for (String groupId : failInviteRoomIds) {
                                WechatXbotChangeFailRecord failRecord = new WechatXbotChangeFailRecord();
                                failRecord.setXbotId(id);
                                failRecord.setRecordId(wechatXbotChangeRecord.getId());
                                failRecord.setGroupId(groupId);
                                failRecord.setFailType("invite");
                                failRecordList.add(failRecord);
                            }
                            for (String groupId : failExitRoomIds){
                                WechatXbotChangeFailRecord failRecord = new WechatXbotChangeFailRecord();
                                failRecord.setXbotId(id);
                                failRecord.setRecordId(wechatXbotChangeRecord.getId());
                                failRecord.setGroupId(groupId);
                                failRecord.setFailType("exit");
                                failRecordList.add(failRecord);
                            }
                            List<WechatXbotChangeSuccessRecord> successRecordList = new ArrayList<>();
                            for (String groupId:allGroupIds){
                                if(!failInviteRoomIds.contains(groupId)&&!failExitRoomIds.contains(groupId)) {
                                    WechatXbotChangeSuccessRecord successRecord = new WechatXbotChangeSuccessRecord();
                                    successRecord.setXbotId(id);
                                    successRecord.setRecordId(wechatXbotChangeRecord.getId());
                                    successRecord.setGroupId(groupId);
                                    successRecordList.add(successRecord);
                                }
                            }
                            List<String> updateCustomerIds = new ArrayList<>();
                            List<String> updateXhsCustomerIds = new ArrayList<>();
                            for(String groupId : groupIds){
                                if(!failInviteRoomIds.contains(groupId)&&!failExitRoomIds.contains(groupId)) {
                                    updateCustomerIds.add(groupId);
                                }
                            }
                            if(!CollectionUtils.isEmpty(updateCustomerIds)){
                                customerGroupInfoMapper.batchUpdate(updateCustomerIds,reqVo.getNewWechatUserId());
                            }
                            if(!CollectionUtils.isEmpty(failRecordList)){
                                wechatXbotChangeFailRecordMapper.batchInsert(failRecordList);
                            }
                            if(!CollectionUtils.isEmpty(successRecordList)){
                                wechatXbotChangeSuccessRecordMapper.batchInsert(successRecordList);
                            }
                        } else {
                            updateRecord.setId(wechatXbotChangeRecord.getId());
                            updateRecord.setFailNum(allGroupIds.size());
                            updateRecord.setSuccessNum(0);
                            updateRecord.setExecStatus(2);
                            redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id), "2");
                            List<WechatXbotChangeFailRecord> failRecordList = new ArrayList<>();
                            for (String groupId:allGroupIds){
                                WechatXbotChangeFailRecord failRecord = new WechatXbotChangeFailRecord();
                                failRecord.setXbotId(id);
                                failRecord.setRecordId(wechatXbotChangeRecord.getId());
                                failRecord.setGroupId(groupId);
                                failRecord.setFailType("invite");
                                failRecordList.add(failRecord);
                            }
                            if(!CollectionUtils.isEmpty(failRecordList)){
                                wechatXbotChangeFailRecordMapper.batchInsert(failRecordList);
                            }
                        }
                        wechatXbotChangeRecordMapper.updateById(updateRecord);
                    });
                }
            }
           return 1;
        } catch (Exception e) {
            log.error("更新机器人异常：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Integer updateRecord(UpdateXbotRecordReqVo reqVo) {
        LambdaQueryWrapper<WechatXbot> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WechatXbot::getIp, reqVo.getIp());
        queryWrapper.eq(WechatXbot::getGuid, reqVo.getGuid());
        WechatXbot  xbot=  wechatXbotMapper.selectOne(queryWrapper);
        if(xbot==null){
            WechatXbot wechatXbot = new WechatXbot();
            wechatXbot.setWechatUserId(reqVo.getWechatUserId());
            wechatXbot.setWechatName(reqVo.getWechatUserName());
            wechatXbot.setWechatAvatar(reqVo.getWechatUserAvatar());
            wechatXbot.setIp(reqVo.getIp());
            wechatXbot.setGuid(reqVo.getGuid());
            wechatXbotMapper.insert(wechatXbot);
        }else {
            WechatXbot wechatXbot = new WechatXbot();
            wechatXbot.setWechatUserId(reqVo.getWechatUserId());
            wechatXbot.setWechatName(reqVo.getWechatUserName());
            wechatXbot.setWechatAvatar(reqVo.getWechatUserAvatar());
            wechatXbotMapper.update(wechatXbot, queryWrapper);
        }
        //删除缓存，重新添加到缓存
        redisUtils.delete(RedisKeyConstant.WECHAT_XBOT_LIST_KEY);
        List<WechatXbotRespVo> list =wechatXbotMapper.queryAll();
        if(!CollectionUtils.isEmpty(list)){
            redisUtils.setObj(RedisKeyConstant.WECHAT_XBOT_LIST_KEY,list);
        }
        return 1;
    }

    @Override
    public Page<XbotChangeRecordRespVo> getChangeRecord(Long id, Integer pageIndex, Integer pageSize) {
        return wechatXbotChangeRecordMapper.queryList(new Page<>(pageIndex, pageSize), id);
    }


    @Override
    public void queryWechatUserList(Long id, Integer pageIndex, Integer pageSize,List<WechatUserListRespVo> list) {
        WechatXbot wechatXbot = wechatXbotMapper.selectById(id);
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("type", "WW_DATA_INTERNAL_LIST_MSG");
        paramJson.put("client_id", wechatXbot.getClientId());
        paramJson.put("is_sync", 1);
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("page_num", pageIndex);
        data.put("page_size", pageSize);
        paramJson.put("data", data);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + wechatXbot.getIp() + ":8086";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("err_code");
            if (errCode == 0) {
                JSONObject dataJson = reultJson.getJSONObject("data");
                Integer total = dataJson.getInt("total");
                Integer totalPage = dataJson.getInt("total_page");
                JSONArray userList = dataJson.getJSONArray("user_list");
                for (int i = 0; i < userList.length(); i++) {
                    JSONObject userJson = userList.getJSONObject(i);
                    WechatUserListRespVo wechatUserListRespVo = new WechatUserListRespVo();
                    wechatUserListRespVo.setWechatUserId(userJson.getString("user_id"));
                    wechatUserListRespVo.setWechatAvatar(userJson.getString("avatar"));
                    wechatUserListRespVo.setWechatName(userJson.getString("username"));
                    list.add(wechatUserListRespVo);
                }
                if(totalPage>pageIndex){
                    pageIndex++;
                    queryWechatUserList(id, pageIndex, pageSize, list);
                }else {
                    return;
                }

            }
        } catch (Exception e) {
            log.error("查询用户列表异常：{}", ExceptionUtils.getThrowables(e));
        }
    }

    @Override
    public ChangeProcessRespVo getChangeProgress(Long id) {
        WechatXbotChangeRecord updateRecord = wechatXbotChangeRecordMapper.queryLatestRecord(id);
        if (updateRecord == null){
            return null;
        }
        ChangeProcessRespVo changeProcessRespVo = new ChangeProcessRespVo();
        if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id,updateRecord.getId()))) {
            Integer execStatus = Integer.parseInt(redisUtils.get(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id,updateRecord.getId())));
            changeProcessRespVo.setExecStatus(execStatus);
        } else {
            changeProcessRespVo.setExecStatus(3);
        }
        if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_TOTAL_NUM_KEY, id,updateRecord.getId()))) {
            changeProcessRespVo.setTotalNum(Integer.parseInt(redisUtils.get(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_TOTAL_NUM_KEY, id,updateRecord.getId()))));
        } else {
            changeProcessRespVo.setTotalNum(0);
        }
        Integer failNum = 0;
        if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,updateRecord.getId()))) {
            failNum = redisUtils.llen(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,updateRecord.getId())).intValue();
        }
        if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,updateRecord.getId()))) {
            failNum += redisUtils.llen(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,updateRecord.getId())).intValue();
        }
        changeProcessRespVo.setFailNum(failNum);
        changeProcessRespVo.setSuccessNum(changeProcessRespVo.getTotalNum() - changeProcessRespVo.getFailNum());

        if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_INDEX_NUM_KEY, id,updateRecord.getId()))) {
            changeProcessRespVo.setIndex(Integer.parseInt(redisUtils.get(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_INDEX_NUM_KEY, id,updateRecord.getId()))));
        } else {
            changeProcessRespVo.setIndex(0);
        }
        return changeProcessRespVo;
    }


    @Override
    public Page<GetBindGroupsRespVo> getBingGroups(Long id,Integer pageIndex,Integer pageSize) {
        Page  page =new Page(pageIndex,pageSize);
        WechatXbot wechatXbot = wechatXbotMapper.selectById(id);
        if(wechatXbot!=null){
            return customerGroupInfoMapper.queryCustGroupByWechatUserId(page,wechatXbot.getWechatUserId());
        }else {
            return new Page<GetBindGroupsRespVo>(pageIndex,pageSize);
        }
    }

    @Override
    public Page<XbotChangeSuccessRecordRespVo> getChangeSuccessRecord(Long recordId, Integer pageIndex, Integer pageSize) {
        Page page = new Page(pageIndex,pageSize);
        return wechatXbotChangeSuccessRecordMapper.queryList(page,recordId);
    }

    @Override
    public Page<XbotChangeSuccessRecordRespVo> getChangeFailRecord(Long recordId, Integer pageIndex, Integer pageSize) {
        Page page = new Page(pageIndex,pageSize);
        return wechatXbotChangeFailRecordMapper.queryList(page,recordId);
    }

    @Override
    public void changeRetry(Long id) {
        QueryWechatXbotRespVo wechatXbotRespVo = wechatXbotMapper.queryById(id);
        WechatXbotChangeRecord updateRecord = wechatXbotChangeRecordMapper.queryLatestRecord(id);
        if (updateRecord == null){
            return;
        }
        updateRecord.setExecStatus(1);
        updateRecord.setUpdateBy(request.getHeader("userId"));
        updateRecord.setUpdateTime(new Date());
        wechatXbotChangeRecordMapper.updateById(updateRecord);
        ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
        redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id,updateRecord.getId()), "1");

        //1.查出所有失败的记录
        List<String> failInviteRoomIds = redisUtils.lrange(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,updateRecord.getId()), 0, -1);
        List<String> failExitRoomIds = redisUtils.lrange(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,updateRecord.getId()), 0, -1);
        List<String> failIds = new ArrayList<>();
        failIds.addAll(failInviteRoomIds);
        failIds.addAll(failExitRoomIds);
        executor.execute(() -> {

            //拉取新机器人失败重试
            List<String> inviteRoomList = redisUtils.lrange(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,updateRecord.getId()), 0, -1);
            if (!CollectionUtils.isEmpty(inviteRoomList)) {
                UpdateXbotUserIdReqVo updateXbotUserIdReqVo = new UpdateXbotUserIdReqVo();
                updateXbotUserIdReqVo.setRoomConversationIds(inviteRoomList);
                updateXbotUserIdReqVo.setId(id);
                updateXbotUserIdReqVo.setUserId(updateRecord.getNewWechatUserId());
                updateXbotUserIdReqVo.setRecordId(updateRecord.getId());
                updateXbotUserIdReqVo.setClientId(wechatXbotRespVo.getClientId());
                updateXbotUserIdReqVo.setIp(wechatXbotRespVo.getIp());
                Result<Boolean> updateXbotResult = wechatFeignService.updateXbotUserId(updateXbotUserIdReqVo);
            }
            //退出群失败重试
            List<String> exitRoomList = redisUtils.lrange(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,updateRecord.getId()), 0, -1);
            if (!CollectionUtils.isEmpty(exitRoomList)) {
                Result<Boolean> updateXbotResult = wechatFeignService.exitRooms(exitRoomList, wechatXbotRespVo.getGuid(), wechatXbotRespVo.getIp(), id,updateRecord.getId());
            }
            WechatXbotChangeRecord updateProccessRecord = new WechatXbotChangeRecord();
            updateProccessRecord.setId(id);
            Integer failNum = 0;
            if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,updateRecord.getId()))) {
                failNum = redisUtils.llen(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,updateRecord.getId())).intValue();
            }
            if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,updateRecord.getId()))) {
                failNum += redisUtils.llen(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,updateRecord.getId())).intValue();
            }
            int totalNum = 0;
            if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_TOTAL_NUM_KEY, id,updateRecord.getId()))) {
                totalNum = Integer.parseInt(redisUtils.get(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_TOTAL_NUM_KEY, id,updateRecord.getId())));
            }
            Integer successNum = totalNum - failNum;
            updateProccessRecord.setFailNum(failNum);
            updateProccessRecord.setSuccessNum(successNum);
            if (failNum > 0 && successNum != totalNum) {
                updateProccessRecord.setExecStatus(4);
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id), "4");
            } else if (failNum == totalNum) {
                updateProccessRecord.setExecStatus(2);
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id), "2");
            } else if (failNum == 0 && successNum == totalNum) {
                updateProccessRecord.setExecStatus(3);
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id), "3");
            } else {
                updateProccessRecord.setExecStatus(3);
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY, id), "3");
            }
            wechatXbotChangeRecordMapper.updateById(updateProccessRecord);

            //重新获取失败记录
            List<String> failInviteRIds = redisUtils.lrange(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id,updateRecord.getId()), 0, -1);
            List<String> failExitRIds = redisUtils.lrange(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id,updateRecord.getId()), 0, -1);
            List<WechatXbotChangeFailRecord> failRecordList = new ArrayList<>();
            for (String groupId : failInviteRIds) {
                WechatXbotChangeFailRecord failRecord = new WechatXbotChangeFailRecord();
                failRecord.setXbotId(id);
                failRecord.setRecordId(updateRecord.getId());
                failRecord.setGroupId(groupId);
                failRecord.setFailType("invite");
                failRecordList.add(failRecord);
            }
            for (String groupId : failExitRIds){
                WechatXbotChangeFailRecord failRecord = new WechatXbotChangeFailRecord();
                failRecord.setXbotId(id);
                failRecord.setRecordId(updateRecord.getId());
                failRecord.setGroupId(groupId);
                failRecord.setFailType("exit");
                failRecordList.add(failRecord);
            }
            List<WechatXbotChangeSuccessRecord> successRecordList = new ArrayList<>();
            List< String>  updateCustomerIds = new ArrayList<>();
            for (String groupId:failIds){
                if(!failInviteRIds.contains(groupId)&&!failExitRIds.contains(groupId)) {
                    WechatXbotChangeSuccessRecord successRecord = new WechatXbotChangeSuccessRecord();
                    successRecord.setXbotId(id);
                    successRecord.setRecordId(updateRecord.getId());
                    successRecord.setGroupId(groupId);
                    successRecordList.add(successRecord);
                }
            }

            for(String groupId : failIds){
                if(!failInviteRoomIds.contains(groupId)&&!failExitRoomIds.contains(groupId)) {
                    updateCustomerIds.add(groupId);
                }
            }
            if(!CollectionUtils.isEmpty(updateCustomerIds)){
                customerGroupInfoMapper.batchUpdate(updateCustomerIds,updateRecord.getNewWechatUserId());
            }
            if(!CollectionUtils.isEmpty(failRecordList)){
                //先删除旧的失败记录，重新添加新的失败记录
                wechatXbotChangeFailRecordMapper.delete(new QueryWrapper<WechatXbotChangeFailRecord>().eq("xbot_id",id).eq("record_id",updateRecord.getId()));
                wechatXbotChangeFailRecordMapper.batchInsert(failRecordList);
            }
            if(!CollectionUtils.isEmpty(successRecordList)){
                //成功记录只需添加即可
                wechatXbotChangeSuccessRecordMapper.batchInsert(successRecordList);
            }
        });
    }

    @Override
    public QueryWechatXbotRespVo getWechatXbotConfig(String ip, String wechatUserId, Integer clientId) {
        return wechatXbotMapper.getWechatXbotConfig(ip, wechatUserId, clientId);
    }

    @Override
    public List<WechatXbotRespVo> queryAll() {
        List<WechatXbotRespVo> list =wechatXbotMapper.queryAll();
        if(!CollectionUtils.isEmpty(list)){
            redisUtils.setObj(RedisKeyConstant.WECHAT_XBOT_LIST_KEY,list);
        }
        return wechatXbotMapper.queryAll();
    }
}

package com.semple.manager.base.service;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.OneStopAuthInfoService;
import com.semple.manager.base.service.ocean.impl.AccountViolationxDetailsServiceImpl;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.feign.out.OceanAdToolsFeigenService;
import com.semple.manager.out.vo.resp.OceanAdScoreTotalRespVo;
import com.semple.manager.out.vo.resp.OceanScoreViolationEventRespVo;
import com.semple.manager.utils.util.Result;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountViolationScoreSyncTest {
    @Mock private RedisUtils redisUtils;
    @Mock private CorporateMapper corporateMapper;
    @Mock private AgentInfoMapper agentInfoMapper;
    @Mock private AcctTypeClassInfoMapper acctTypeClassInfoMapper;
    @Mock private OneStopAuthInfoService oneStopAuthInfoService;
    @Mock private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;
    @Mock private OceanAdToolsFeigenService oceanAdToolsFeigenService;
    @Mock private AccountViolationDetailsMapper accountViolationsMapper;
    @Mock private OceanAdvertiserInfoMapper oceanAdvertiserInfoMapper;
    @InjectMocks private AccountViolationxDetailsServiceImpl service;

    @ParameterizedTest
    @CsvSource({
            "3, 9, 8, true, false",
            "3, 8.00, 8, false, false",
            "1, 8, 8, true, true"
    })
    void writesScoreCorrectionsButOnlyEntersAppealNotificationOnStatusChange(
            int oldStatus, BigDecimal oldScore, BigDecimal newScore, boolean writes, boolean checksNotification) {
        ReflectionTestUtils.setField(service, "baseMapper", accountViolationsMapper);
        when(redisUtils.lock(anyString(), anyString(), anyInt())).thenReturn(true);
        when(redisUtils.hget(anyString(), eq("accessToken"))).thenReturn("token");
        Corporate corporate = new Corporate();
        corporate.setId(1L);
        when(corporateMapper.selectList(any())).thenReturn(List.of(corporate));
        AgentInfo agent = new AgentInfo();
        agent.setId(2L);
        agent.setCorporateId(1L);
        agent.setPlatformId("OCEAN");
        when(agentInfoMapper.selectList(any())).thenReturn(List.of(agent));
        AcctTypeClassInfo accountClass = new AcctTypeClassInfo();
        accountClass.setId(3L);
        accountClass.setAcctTypeClassName("巨量广告");
        when(acctTypeClassInfoMapper.queryIdByPlatformId("OCEAN")).thenReturn(List.of(accountClass));
        when(oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(2L, "OCEAN_AD"))
                .thenReturn(List.of(new OneStopAuthInfoRespVo()));
        AdvertiserAcctInfo advertiser = new AdvertiserAcctInfo();
        advertiser.setAdvertiserId(4L);
        when(advertiserAcctInfoMapper.findAdvertiserInfosByAgentIdAndacctTypeClassId(2L, 3L))
                .thenReturn(List.of(advertiser));
        OceanAdScoreTotalRespVo total = new OceanAdScoreTotalRespVo();
        total.setScore(8);
        when(oceanAdToolsFeigenService.getScoreTotalList(eq("token"), eq(4L), eq("AD"), anyString()))
                .thenReturn(Result.success(List.of(total)));
        OceanScoreViolationEventRespVo event = new OceanScoreViolationEventRespVo();
        event.setEventId(5L);
        event.setIllegalType("GENERAL");
        event.setStatus("FAILAPPEAL");
        event.setScore(newScore);
        event.setCreateTime(LocalDate.now() + " 00:00:00");
        when(oceanAdToolsFeigenService.getScoreViolationEvent(eq("token"), eq(4L), eq("AD"), anyString(), anyString()))
                .thenReturn(Result.success(List.of(event)));
        AccountViolationDetails stored = new AccountViolationDetails();
        stored.setEventId(5L);
        stored.setStatus(oldStatus);
        stored.setScore(oldScore);
        when(accountViolationsMapper.selectList(any())).thenReturn(List.of(stored));
        if (checksNotification) {
            OceanAdvertiserInfo disabled = new OceanAdvertiserInfo();
            disabled.setAdvertiserStatus("STATUS_DISABLE");
            when(oceanAdvertiserInfoMapper.selectOne(any())).thenReturn(disabled);
        }

        service.syncAccountViolationDetails();

        verify(accountViolationsMapper, times(writes ? 1 : 0)).updateById(stored);
        assertEquals(writes ? newScore : oldScore, stored.getScore());
        assertEquals(writes ? 3 : oldStatus, stored.getStatus());
        verify(oceanAdvertiserInfoMapper, times(checksNotification ? 1 : 0)).selectOne(any());
    }
}

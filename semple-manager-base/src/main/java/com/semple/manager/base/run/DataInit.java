package com.semple.manager.base.run;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.service.ocean.CorporateConfigService;
import com.semple.manager.base.service.ocean.CorporateService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.CorporateRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName DataInit
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/19 17:02
 * @Version 1.0
 */

@Component
@Order(1)
public class DataInit implements CommandLineRunner {


    @Autowired
    private AgentInfoMapper agentInfoMapper;


    @Autowired
    private CorporateService corporateService;


    @Autowired
    private CorporateConfigService corporateConfigService;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public void run(String... args) throws Exception {
        QueryWrapper queryWrapper= new QueryWrapper();
        List<AgentInfo> agentInfoList = agentInfoMapper.selectList(queryWrapper);
        Map<String,List<Long>> agetMap = new HashMap<>();
        agentInfoList.forEach(agent->{
            String corporateId =String.valueOf(agent.getCorporateId());
            if(agetMap.containsKey(corporateId)){
                List<Long> agetIds =agetMap.get(corporateId);
                agetIds.add(agent.getId());
                agetMap.put(corporateId,agetIds);
            }else{
                List<Long> agetIds = new ArrayList<>();
                agetIds.add(agent.getId());
                agetMap.put(corporateId,agetIds);
            }
        });
        agetMap.forEach((key,value)->{
            redisUtils.setObj(String.format(RedisKeyConstant.CORPORATE_AGENTS_KEY,key),value);
        });

        List<CorporateRespVo> corporateList = corporateService.findList();
        corporateList.forEach(corporate->{
            CorporateConfigRespVo corporateConfig =corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporate.getId(),"TOKEN_KEY");
            if(corporateConfig!=null) {
                String config = corporateConfig.getConfig();
                JSONObject configJson = new JSONObject(config);
                redisUtils.set(String.format(RedisKeyConstant.CORPORATE_PRIVATEKEY_KEY,corporate.getId()), configJson.getString("privateKey"));
            }
        });
    }
}

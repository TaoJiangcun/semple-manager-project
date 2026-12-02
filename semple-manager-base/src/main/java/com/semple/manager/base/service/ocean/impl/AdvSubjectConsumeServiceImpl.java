package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.aop.AuthorizeAspect;
import com.semple.manager.base.bean.vo.GetSubjectCustVo;
import com.semple.manager.base.mapper.ContractApprovalMapper;
import com.semple.manager.base.mapper.ContractAssociationApprovalMapper;
import com.semple.manager.base.mapper.ocean.OceanConsumeHistoryMapper;
import com.semple.manager.base.service.ocean.AdvSubjectConsumeService;
import com.semple.manager.base.vo.req.QueryAdvSubjectConsumeReqVo;
import com.semple.manager.base.vo.resp.AdvSujectConsumeRespVo;
import com.semple.manager.base.vo.resp.CustInfoRespVo;
import com.semple.manager.base.vo.resp.ocean.ContractCountRespVo;
import com.semple.manager.utils.util.CommonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AdvSubjectConsumeServiceImpl implements AdvSubjectConsumeService {


    private final OceanConsumeHistoryMapper oceanConsumeHistoryMapper;


    private final ContractApprovalMapper contractApprovalMapper;

    private final ContractAssociationApprovalMapper contractAssociationApprovalMapper;

    @Override
    public Page<AdvSujectConsumeRespVo> queryList(QueryAdvSubjectConsumeReqVo reqVo) {
        DataAuthParam dataAuthParam = buildDataAuthParam();
        // 主查询下推到数据库，确保 custId、数据权限、关联合同和打款率筛选后再分页。
        Page<AdvSujectConsumeRespVo> page = oceanConsumeHistoryMapper.queryAdvSubjectConsumePage(
                new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()),
                reqVo,
                dataAuthParam.getDataScope(),
                dataAuthParam.getUserIdList()
        );
        // 所属客户列表只用于当前页展示，避免像旧逻辑一样为全量主体补充客户信息。
        fillCustList(page.getRecords(), reqVo.getCorporateId());
        return page;
    }

    private DataAuthParam buildDataAuthParam() {
        Map<String, Object> menuMap = AuthorizeAspect.DATA_AUTH_THREAD_LOCAL.get();
        if (CollectionUtils.isEmpty(menuMap) || Boolean.TRUE.equals(menuMap.get("isAdmin"))) {
            return new DataAuthParam(null, Collections.emptyList());
        }
        Integer dataScope = (Integer) menuMap.get("dataScope");
        List<String> userIdList = (List<String>) menuMap.get("userIdList");
        return new DataAuthParam(dataScope, userIdList == null ? Collections.emptyList() : userIdList);
    }

    private void fillCustList(List<AdvSujectConsumeRespVo> records, Long corporateId) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        // 当前页 companyId 去重后批量查询客户，避免 N+1 查询。
        List<Long> companyIds = records.stream()
                .map(AdvSujectConsumeRespVo::getCompanyId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(companyIds)) {
            return;
        }

        List<GetSubjectCustVo> getSubjectCustList = oceanConsumeHistoryMapper.getSubjectCust(companyIds, corporateId);
        if (CollectionUtils.isEmpty(getSubjectCustList)) {
            return;
        }
        Map<Long, List<GetSubjectCustVo>> companyIdMap = getSubjectCustList.stream()
                .collect(Collectors.groupingBy(GetSubjectCustVo::getCompanyId));

        records.forEach(item -> {
            List<GetSubjectCustVo> list = companyIdMap.get(item.getCompanyId());
            if (CollectionUtils.isEmpty(list)) {
                return;
            }
            item.setCustList(list.stream().map(custVo -> {
                CustInfoRespVo vo = new CustInfoRespVo();
                vo.setCustId(custVo.getCustId());
                vo.setCustName(custVo.getCustName());
                vo.setResponsName(custVo.getResponseName());
                return vo;
            }).collect(Collectors.toList()));
        });
    }

    private static class DataAuthParam {
        private final Integer dataScope;
        private final List<String> userIdList;

        private DataAuthParam(Integer dataScope, List<String> userIdList) {
            this.dataScope = dataScope;
            this.userIdList = userIdList;
        }

        public Integer getDataScope() {
            return dataScope;
        }

        public List<String> getUserIdList() {
            return userIdList;
        }
    }

    @Override
    public Map<String, Long> getAssconciaNum(String companyName, String startDate, String endDate, Long corporateId) {
        Map<String, Long> result = new HashMap<>();
        List<String> companyNames = new ArrayList<>();
        companyNames.add(companyName);
        //通过主体名称获取关联合同书，  查询审批列表（审批中状态）和合同列表（排除已失效和终止合同状态合同）  获取 主体关联合同数
        Map<String, Long> subjectContractCountMap = this.matchSubjectNames(corporateId, companyNames).stream().collect(Collectors.toMap(ContractCountRespVo::getCompanyName, ContractCountRespVo::getNum));
        // 通过主体名称获取其他合同，查询审批中和已通过的状态数据
        List<Map<String, Object>> subjectOtherContractCountList = contractAssociationApprovalMapper.getSubjectContractCount(corporateId, CommonUtils.convertChineseBracketsToEnglish(companyNames));
        // 获取主体关联其他合同数
        Map<String, Long> subjectOtherContractCountMap = CollectionUtils.isEmpty(subjectOtherContractCountList) ? Collections.EMPTY_MAP : subjectOtherContractCountList.stream().collect(Collectors.toMap(item -> (String) item.get("companyName"), item -> (Long) item.get("num")));
        //这里取值写反了，前端也反着写，就不用改了
        result.put("otherNum", subjectContractCountMap.getOrDefault(CommonUtils.convertChineseBracketsToEnglish(companyName), 0L));
        result.put("assconciaNum", subjectOtherContractCountMap.getOrDefault(companyName, 0L));
        return result;
    }

    /**
     * 匹配公司信息
     * @param corporateId
     * @param companyNames
     * @return
     */
    public List<ContractCountRespVo> matchSubjectNames(Long corporateId, List<String> companyNames) {
        if (CollectionUtil.isEmpty(companyNames)) {
            return Collections.EMPTY_LIST;
        }

        List<ContractCountRespVo> list = contractApprovalMapper.getSubjectContractCount(corporateId);
        if (CollectionUtil.isEmpty(list)) {
            return Collections.EMPTY_LIST;
        }

        List<ContractCountRespVo> retList = new ArrayList<>();
        List<String> companyNameList = null;
        for (ContractCountRespVo countRespVo : list) {
            if (countRespVo.getNum() == 0) {
                continue;
            }
            companyNameList = Arrays.asList(countRespVo.getCompanyName().split(","));
            for (String companyName : companyNameList) {
                retList.add(new ContractCountRespVo(companyName, countRespVo.getNum()));
            }
        }

        retList = retList.stream().map(x -> {
            x.setCompanyName(CommonUtils.convertChineseBracketsToEnglish(x.getCompanyName()));
            return x;
        }).collect(Collectors.toList());

        companyNames = CommonUtils.convertChineseBracketsToEnglish(companyNames);

        //合并相同的key 并且过滤中英文括号
        List<String> finalCompanyNames = companyNames;
        return retList.stream()
                .collect(Collectors.groupingBy(
                        ContractCountRespVo::getCompanyName,
                        TreeMap::new, // 如需保持顺序用 TreeMap，不需要顺序用 HashMap
                        Collectors.summingLong(vo -> vo.getNum() != null ? vo.getNum() : 0L)
                ))
                .entrySet().stream()
                .filter(entry -> finalCompanyNames.contains(entry.getKey()))
                .map(entry -> {
                    ContractCountRespVo vo = new ContractCountRespVo();
                    vo.setCompanyName(entry.getKey());
                    vo.setNum(entry.getValue());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    
}

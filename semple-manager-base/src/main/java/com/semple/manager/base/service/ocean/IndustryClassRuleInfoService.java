package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.IndustryClassRuleInfo;
import com.semple.manager.base.vo.req.AddIndustryClassRuleInfo;
import com.semple.manager.base.vo.resp.QueryIndustryClassRuleInfoListRespVo;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface IndustryClassRuleInfoService
 * @date 2024/7/26
 * @description 行业分类规则service
 */
public interface IndustryClassRuleInfoService extends IService<IndustryClassRuleInfo> {
    /**
     * @author feilong
     * @description // 修改行业分类信息
     * @date  2024/9/10 下午2:37
     * @param id
     * @param industryClassRuleInfo
     * @param updateBy
     * @param operation  操作标识 1 更新， 2 删除
     * @return * @return {@link boolean }
     **/
    boolean update(Long id, List<AddIndustryClassRuleInfo> industryClassRuleInfo, String updateBy, Integer operation);


    Page<QueryIndustryClassRuleInfoListRespVo> findPage(Integer pageIndex, Integer pageSize, Long industryClassId);

    /***
     * @author feilong
     * @description //通过一级行业，二级行业，投放规则查询生效中的行业分类规则
     * @date  2024/8/17 上午10:08
     * @param firstIndustryId
     * @param secondIndustryId
     * @param distributionModeId
     * @return * @return {@link List < IndustryClassRuleInfo> }
     **/
    List<QueryIndustryClassRuleInfoListRespVo> findList(Long acctTypeId, Long firstIndustryId, Long secondIndustryId, Long distributionModeId);

    /**
     * 获取行业分类（生效中）
     * key:账户类型Id+一级行业id+二级行业id+投放形式
     * value:行业分类id
     */
    Map<String, Long> getIndustryMap();

}

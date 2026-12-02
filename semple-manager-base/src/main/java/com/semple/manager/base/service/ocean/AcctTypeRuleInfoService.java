package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AcctTypeRuleInfo;
import com.semple.manager.base.vo.req.AcctTypeRuleCopyReqVo;
import com.semple.manager.base.vo.resp.AcctTypeRuleInfoRespVo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface IndustryClassRuleInfoService
 * @date 2024/7/24
 * @description 行业分类规则信息
 */
public interface AcctTypeRuleInfoService extends IService<AcctTypeRuleInfo> {

    /**
     * @author feilong
     * @description //新增账户分类规则
     * @date  2024/7/25 下午2:13
     * @param acctTypeRuleInfo
     * @param createBy
     * @return * @return {@link boolean }
     **/
    boolean insert(AcctTypeRuleInfo acctTypeRuleInfo, String createBy);

    /***
     * @author feilong
     * @description //修改账户分类规则
     * @date  2024/7/25 下午2:14
     * @param id
     * @param acctTypeRuleInfo
     * @param updateBy
     * @return * @return {@link boolean }
     **/
    boolean updateById(Long id, AcctTypeRuleInfo acctTypeRuleInfo, String updateBy);

    /**
     * @author feilong
     * @description //删除规则
     * @date  2024/7/25 下午5:07
     * @param id  
     * @return * @return {@link boolean }
     **/
    boolean deleteById(Long id, String updateBy);

    /***
     * @author feilong
     * @description //开规则
     * @date  2024/7/25 下午5:08
     * @param id
     * @return * @return {@link boolean }
     **/
    boolean openRuleById(Long id, AcctTypeRuleInfo acctTypeRuleInfo,String updateBy);

    Boolean updateEffectiveStatusById(Long id);
    /**
     * @author feilong
     * @description //关闭规则
     * @date  2024/7/25 下午5:08
     * @param id
     * @return * @return {@link boolean }
     **/
    boolean closeRuleById(Long id, String updateBy);


    /**
     * @author feilong
     * @description 复制规则
     * @date  2024/7/25 下午5:08
     * @param reqVo
     * @param userId
     **/
    boolean copyRule(AcctTypeRuleCopyReqVo reqVo, String userId);

    /**
     * @author feilong
     * @description // 根据id获取规则信息
     * @date  2024/7/25 下午6:34
     * @param id
     * @return * @return {@link AcctTypeRuleInfoRespVo }
     **/
    AcctTypeRuleInfoRespVo findById(Long id);

    /**
     * @author feilong
     * @description // 分页查询规则信息
     * @date  2024/7/25 下午6:34
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Page<AcctTypeRuleInfoRespVo> }
     **/
    Page<AcctTypeRuleInfoRespVo> finPage(Integer pageIndex, Integer pageSize, Long acctTypeId, String effectiveStatusCode);

    List<AcctTypeRuleInfoRespVo> finSelect(Long acctTypeId, String effectiveStatusCode);
}

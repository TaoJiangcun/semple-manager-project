package com.semple.manager.base.vo.req.tx;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName UpdateAdvAcctInfoReqVo
 * @Description 腾讯批量更新广告账户信息请求vo
 * @Author aofaming
 * @Date 2024/7/2 17:36
 * @Version 1.0
 */
@Data
public class TxUpdateBatchAdvAcctInfoReqVo implements Serializable {

    private List<Long> ids;
    //代理商
    @NotNull(message = "所属代理商不能为空")
    private Long agentId;

    private String custId;

    // 查询广告账户的选项,1:查询全部账户，2:筛选账户 3：指定账户
    private Integer option;

    /**
     * 指定id,录入时换行
     */
    private String idStr;

    /**
     * 编辑的客户
     */
    private String editCustId;
     /**
       * 编辑的行业分类
       */
    private Long industryClassId;


}

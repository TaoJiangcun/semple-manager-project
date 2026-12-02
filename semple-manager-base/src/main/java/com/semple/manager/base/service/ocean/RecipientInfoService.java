package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RecipientInfo;
import com.semple.manager.base.bean.ocean.TokenResult;
import com.semple.manager.base.bean.vo.ComTokenVo;
import com.semple.manager.base.vo.req.AddRecipientInfoReqVo;
import com.semple.manager.base.vo.req.RecipientInfoSendFeiShuReqVo;
import com.semple.manager.base.vo.resp.QueryRecipientInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRecipientInfoSelectRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface RecipientInfoMapper
 * @date 2024/7/4
 * @description 收款账户信息service
 */
public interface RecipientInfoService extends IService<RecipientInfo> {

    /**
     * @author feilong
     * @description //添加收款账户信息
     * @date  2024/7/4 下午5:50
     * @param addRecipientInfo
     * @return * @return {@link Result< QueryRecipientInfoRespVo > }
     **/
    Boolean insert(Long corporateId,String createBy, AddRecipientInfoReqVo addRecipientInfo);

    /***
     * @author feilong
     * @description //修改收款账户信息
     * @date  2024/8/13 下午2:56
     * @param id
     * @param addRecipientInfo
     * @param updateBy
     * @return * @return {@link Boolean }
     **/
    Boolean update(Long id, AddRecipientInfoReqVo addRecipientInfo, String updateBy);


    /**
     * @author feilong
     * @description //分页获取收款账户信息
     * @date  2024/7/4 下午5:53
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Result<List< QueryRecipientInfoRespVo>> }
     **/
    Page<QueryRecipientInfoRespVo> findPage(Long corporateId,String accountTypeCode,String receiptName, String bankCardNum, Integer pageIndex, Integer pageSize);

    /***
     * @author feilong
     * @description //收款账户选择器
     * @date  2024/9/9 上午10:40
     * @param custId
     * @return * @return {@link List<QueryRecipientInfoSelectRespVo> }
     **/
    List<QueryRecipientInfoSelectRespVo> findSelect(Long corporateId, String custId, String accountTypeCode);


    Boolean sendTextMessage(Long corporateId, RecipientInfoSendFeiShuReqVo recipientInfoSendFeiShuReqVo);

    TokenResult getRecipComTokens(Long cpId,String accountType,ComTokenVo comTokenVo);

    List<RecipientInfo> getRefundApplicationComs(Long cpId);



    /**
     * @Return boolean
     * @Author feilong
     * @Date 2026/5/14 16:22
     * @Description 首次上线修复收款账户消息数据
     */
    boolean FixData();

}

package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.RecipientInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryRecipientInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRecipientInfoSelectRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface RecipientInfoMapper
 * @date 2024/7/4
 * @description 收款信息mapper
 */
@Mapper
public interface RecipientInfoMapper extends BaseMapper<RecipientInfo> {

    @DataPermission
    IPage<QueryRecipientInfoRespVo> findPage(Page<QueryRecipientInfoRespVo> page, @Param(Constants.WRAPPER) Wrapper<RecipientInfo> wrapper);

    /***
     * @author feilong
     * @description //收款账户选择器
     * @date  2024/9/9 上午10:41
     * @param wrapper
     * @return * @return {@link List<QueryRecipientInfoSelectRespVo> }
     **/
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_HEAD,filter = "head_id")
    List<QueryRecipientInfoSelectRespVo> findSelectList(@Param(Constants.WRAPPER) Wrapper<RecipientInfo> wrapper);

    /**
     * @author feilong
     * @description //获取指定公司下指定银行卡号的信息
     * @date  2024/9/12 上午9:56
     * @param corporateId
     * @param bankCardNum
     * @return * @return {@link List< RecipientInfo> }
     **/
    List<RecipientInfo> findByCorporateIdAndBankCardNum(@Param("corporateId")Long corporateId,@Param("bankCardNum")String bankCardNum);



    /***
     * 根据收款账户，和收款账号或者后四位查询收款账户
     * @author aofaming
     * @date 2024/9/25 14:59
       * @param receiptName
 * @param bankCardNum
       * @return List<RecipientInfo>
     */
    List<RecipientInfo> getByNameAndNum(@Param("receiptName") String receiptName,@Param("bankCardNum") String bankCardNum);

    void uptRecipTokenById(@Param("id") Long id,@Param("comToken") String comToken);

    String getReceiptNameByRecipToken(@Param("recipToken") String recipToken);

    @Select("select com_token from recipient_info where receipt_name=#{receiptName} limit 1")
    String getReceiptTokenByRecipName(@Param("receiptName") String receiptName);
}

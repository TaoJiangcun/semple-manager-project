package com.semple.manager.out.constants;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName BaseConstant
 * @Description 基本常量
 * @Author aofaming
 * @Date 2023/12/4 17:15
 * @Version 1.0
 */
public class OutBaseConstant {



    /**巨量返回成功编码**/
    public static final BigDecimal OCEAN_SUCCESS_CODE = BigDecimal.ZERO;

    /**巨量广告 星裴用户 accesstoken key**/
    public static final String OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY="ocean:ad:semple:accesstoken:";

    /**巨量广告 优嘉泽用户 accesstoken key**/
    public static final String OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY="ocean:ad:youjiaze:accesstoken:";


    /**巨量千川 星裴用户 accesstoken key**/
    public static final String OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY="ocean:qianchuan:semple:accesstoken:";

    /**巨量千川 优嘉泽用户 accesstoken key**/
    public static final String OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY="ocean:qianchuan:youjiaze:accesstoken:";


    /**巨量千川 获取 对应的广告主列表 千川素材广告报表 accesstoken key**/
    public static final String OCEAN_QIANCHUAN_MATERIAL_ACCOUNT_LIST = "ocean:qianchuan:material:account:list";


    /**巨量广告 获取 对应的广告主列表 广告素材广告报表 redis key**/
    public static final String OCEAN_AD_MATERIAL_ACCOUNT_LIST = "ocean:ad:material:account:list";

    /**巨量千川 获取  千川素材广告字段列表 redis key**/
    public static final String OCEAN_QIANCHUAN_MATERIAL_FILED_LIST = "ocean:qianchuan:material:filed:list";


    /**巨量千川 获取  千川素材广告字段列表 accesstoken key**/
    public static final String OCEAN_QIANCHUAN_SEMPLE_AD_LOG_ACCOUNT_LIST="ocean:qianchuan:semple:adlog:account:list";


    /**巨量广告 获取  广告账户列表  key**/
    public static final String OCEAN_AD_SEMPLE_AD_LOG_ACCOUNT_LIST="ocean:ad:semple:adlog:account:list";


    /**巨量广告 转账类型 : 通用预付**/
    public static final String OCEAN_AD_TRANSFER_TYPE_PREPAY_UNIVERSAL = "PREPAY_UNIVERSAL";

    /**巨量千川 转账类型 : 预付-通用**/
    public static final String OCEAN_QIANCHUAN_TRANSFER_TYPE_PREPAY_GENERAL = "PREPAY_GENERAL";


    /**代理商类型： 星裴**/
    public static final String AGENT_TYPE_SEMPLE="semple";

    /**代理商类型： 优嘉泽**/
    public static final String AGENT_TYPE_YOUJIAZE="youjiaze";

    /**连山云 实时数据推送 表名**/
    public static final String LIANSHAN_REALTIME_TABLENAME="lianshan_realtime_";


    /**企业微信 accesstoken **/
    public static final String WORK_WECHAT_ACCESS_TOKEN_KEY="work:wechat:accesstoken:";
    /**企业微信客户充值 rediskey **/
    public static final String WORK_WECHAT_CUST_RECHARGE_KEY="work:wechat:cust:recharge:";
    /**企业微信客户退款 rediskey **/
    public static final String WORK_WECHAT_CUST_REFUND_KEY="work:wechat:cust:refund:";

    /**企业微信客户退现金 rediskey **/
    public static final String WORK_WECHAT_CUST_CASH_KEY="work:wechat:cust:cash:";

    /**文件上传临时目录***/
    public static final String TEMP_PATH ="/usr/local/file/";

    /**文件上传方式  网址上传**/
    public static final String UPLOAD_TYPE_URL="UPLOAD_BY_URL";

    /**文件上传方式  文件上传**/
    public static final String UPLOAD_TYPE_FILE="UPLOAD_BY_FILE";

    public static final String HuaWeiApiTokenKey = "huawei:api:token";


    /**指定的客户端**/
    public static final Map<String,String> proclientMap = new HashMap<String, String>(){
        {
            put("1", "星裴小助手");
            put("2", "小助手");
            put("3", "小助手");
        }
    };

    /**指定的客户端**/
    public static final Map<String,String> testclientMap = new HashMap<String, String>(){
        {
            put("1", "敖发明");
            put("2", "张望成");
        }
    };
}

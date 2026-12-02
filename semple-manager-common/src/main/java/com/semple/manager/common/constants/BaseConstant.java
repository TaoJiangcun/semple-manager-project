package com.semple.manager.common.constants;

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
public class BaseConstant {


    /**
     * 巨量返回成功编码
     **/
    public static final BigDecimal OCEAN_SUCCESS_CODE = BigDecimal.ZERO;

    /**
     * 巨量广告 博芯用户 accesstoken key
     **/
    public static final String OCEAN_AD_BOXIN_ACCESS_TOKEN_KEY = "ocean:ad:boxin:accesstoken:";

    /**
     * 巨量千川 博芯用户 accesstoken key
     **/
    public static final String OCEAN_QIANCHUAN_BOXIN_ACCESS_TOKEN_KEY = "ocean:qianchuan:boxin:accesstoken:";

    /**
     * 巨量广告 星裴用户 accesstoken key
     **/
    public static final String OCEAN_AD_SEMPLE_ACCESS_TOKEN_KEY = "ocean:ad:semple:accesstoken:";

    /**
     * 巨量广告 优嘉泽用户 accesstoken key
     **/
    public static final String OCEAN_AD_YOUJIAZE_ACCESS_TOKEN_KEY = "ocean:ad:youjiaze:accesstoken:";


    /**
     * 巨量千川 星裴用户 accesstoken key
     **/
    public static final String OCEAN_QIANCHUAN_SEMPLE_ACCESS_TOKEN_KEY = "ocean:qianchuan:semple:accesstoken:";

    /**
     * 巨量千川 优嘉泽用户 accesstoken key
     **/
    public static final String OCEAN_QIANCHUAN_YOUJIAZE_ACCESS_TOKEN_KEY = "ocean:qianchuan:youjiaze:accesstoken:";

    /**
     * 巨量千川 星裴用户 token key
     **/
    public static final String OCEAN_QIANCHUAN_SEMPLE_TOKEN_KEY = "ocean:qianchuan:semple:token:";

    /**
     * 巨量千川 获取 对应的广告主列表 千川素材广告报表 accesstoken key
     **/
    public static final String OCEAN_QIANCHUAN_MATERIAL_ACCOUNT_LIST = "ocean:qianchuan:material:account:list";


    /**
     * 巨量广告 获取 对应的广告主列表 广告素材广告报表 redis key
     **/
    public static final String OCEAN_AD_MATERIAL_ACCOUNT_LIST = "ocean:ad:material:account:list";

    /**
     * 巨量千川 获取  千川素材广告字段列表 redis key
     **/
    public static final String OCEAN_QIANCHUAN_MATERIAL_FILED_LIST = "ocean:qianchuan:material:filed:list";


    /**
     * 巨量千川 获取  千川素材广告字段列表 accesstoken key
     **/
    public static final String OCEAN_QIANCHUAN_AD_LOG_ACCOUNT_LIST = "ocean:qianchuan:adlog:account:list";


    /**
     * 巨量广告 获取  广告账户列表  key
     **/
    public static final String OCEAN_AD_AD_LOG_ACCOUNT_LIST = "ocean:ad:adlog:account:list";




    /**
     * 转账方向，以目标账户视角  转入
     **/
    public static final String TRANSFER_DIRECTION_IN = "TRANSFER_IN";

    /**
     * 转账方向，以目标账户视角  转出
     **/
    public static final String TRANSFER_DIRECTION_OUT = "TRANSFER_OUT";


    /**
     * 代理商类型： 星裴
     **/
    public static final String AGENT_TYPE_SEMPLE = "semple";

    /**
     * 代理商类型： 优嘉泽
     **/
    public static final String AGENT_TYPE_YOUJIAZE = "youjiaze";


    /**
     * 代理商类型： 博芯
     **/
    public static final String AGENT_TYPE_BOXIN = "boxin";


    /**
     * 账户类型： 千川
     **/
    public static final String ACCOUNT_TYPE_QIANCHUAN="qianchuan";


    /**
     * 账户类型： ad
     **/
    public static final String ACCOUNT_TYPE_AD="ad";

    /**
     * 连山云 实时数据推送 表名
     **/
    public static final String LIANSHAN_REALTIME_TABLENAME = "lianshan_realtime_";

    /**
     * 企业微信 accesstoken
     **/
    public static final String WORK_WECHAT_ACCESS_TOKEN_KEY = "work:wechat:accesstoken:";
    /**
     * 企业微信客户充值 rediskey
     **/
    public static final String WORK_WECHAT_CUST_RECHARGE_KEY = "work:wechat:cust:recharge:";
    /**
     * 企业微信客户退款 rediskey
     **/
    public static final String WORK_WECHAT_CUST_REFUND_KEY = "work:wechat:cust:refund:";

    /**
     * 小红书——企业微信客户充值 rediskey
     **/
    public static final String WORK_WECHAT_CUST_XHS_RECHARGE_KEY = "work:wechat:cust:xhs:recharge:";
    /**
     * 小红书——企业微信客户退款 rediskey
     **/
    public static final String XHS_WORK_WECHAT_CUST_XHS_REFUND_KEY = "work:wechat:cust:xhs:refund:";



    /**
     * 企业微信客户钱包充值 rediskey
     **/
    public static final String WORK_WECHAT_CUST_WALLET_RECHARGE_KEY = "work:wechat:cust:wallet:recharge:";


    /**
     * 企业微信客户钱包退款 rediskey
     **/
    public static final String WORK_WECHAT_CUST_WALLET_REFUND_KEY = "work:wechat:cust:wallet:refund:";



    /**
     * 企业微信客户腾讯钱包充值 rediskey
     **/
    public static final String WORK_WECHAT_CUST_TX_WALLET_RECHARGE_KEY = "work:wechat:cust:tx:wallet:recharge:";


    /**
     * 企业微信客户腾讯钱包退款 rediskey
     **/
    public static final String WORK_WECHAT_CUST_TX_WALLET_REFUND_KEY = "work:wechat:cust:tx:wallet:refund:";


    /**
     * 企业微信客户退现金 rediskey
     **/
    public static final String WORK_WECHAT_CUST_CASH_KEY = "work:wechat:cust:cash:";


    /**
     * 企业微信客户转账 rediskey
     **/
    public static final String WORK_WECHAT_CUST_TRANSFER_KEY = "work:wechat:cust:transfer:";


    /****
     * 腾讯广告充值
     */
    public static final String WORK_WECHAT_CUST_TX_RECHARGE_KEY = "work:wechat:cust:tx:recharge:";



    /****
     * 腾讯广告退款
     */
    public static final String WORK_WECHAT_CUST_TX_REFUND_KEY = "work:wechat:cust:tx:refund:";


    /**
     * 文件上传临时目录
     ***/
    public static final String TEMP_PATH = "/usr/local/file/";

    /**
     * 文件上传方式  网址上传
     **/
    public static final String UPLOAD_TYPE_URL = "UPLOAD_BY_URL";

    /**
     * 文件上传方式  文件上传
     **/
    public static final String UPLOAD_TYPE_FILE = "UPLOAD_BY_FILE";

    /**
     * 巨量广告 获取  广告账户列表  key
     **/
    public static final String OCEAN_AD_SEMPLE_ADPLAN_ACCOUNT_LIST = "ocean:ad:semple:adplan:account:list";

    /**
     * 巨量广告 获取  广告账户列表  key
     **/
    public static final String OCEAN_AD_YOUJIAZE_ADPLAN_ACCOUNT_LIST = "ocean:ad:youjiaze:adplan:account:list";


    /**
     * 巨量广告 获取  广告账户列表  key
     **/
    public static final String OCEAN_QIANCHUAN_YOUJIAZE_ADPLAN_ACCOUNT_LIST = "ocean:qianchuan:youjiaze:adplan:account:list";

    /**
     * 巨量千川 获取  千川素材广告字段列表 accesstoken key
     **/
    public static final String OCEAN_QIANCHUAN_SEMPLE_ADPLAN_ACCOUNT_LIST = "ocean:qianchuan:semple:adplan:account:list";

    /**
     * 巨量广告 星裴广告计划投放时间段
     **/
    public static final String OCEAN_AD_SEMPLE_ADPLAN_SCHEDULE_TIME = "ocean:ad:semple:adplan:schedule:time";

    /**
     * 巨量广告 优嘉泽广告计划投放时间段
     **/
    public static final String OCEAN_AD_YOUJIAZE_ADPLAN_SCHEDULE_TIME = "ocean:ad:youjiaze:adplan:schedule:time";

    /**
     * 巨量千川 优嘉泽广告计划投放时间段
     **/
    public static final String OCEAN_QIANCHUAN_YOUJIAZE_ADPLAN_SCHEDULE_TIME = "ocean:qianchuan:youjiaze:adplan:schedule:time";

    /**
     * 巨量千川 星裴广告计划投放时间段
     **/
    public static final String OCEAN_QIANCHUAN_SEMPLE_ADPLAN_SCHEDULE_TIME = "ocean:qianchuan:semple:adplan:schedule:time";


    /**
     * 巨量广告 获取  广告账户列表  key
     **/
    public static final String OCEAN_AD_SEMPLE_AD_LOG_ACCOUNT_LIST = "ocean:ad:semple:adlog:account:list";


    public static final String OCEAN_AD_YOUJIAZE_AD_LOG_ACCOUNT_LIST = "ocean:ad:youjiaze:adlog:account:list";


    public static final String OCEAN_AD_BOXIN_AD_LOG_ACCOUNT_LIST = "ocean:ad:boxin:adlog:account:list";


    /**
     * 巨量千川 获取  千川素材广告字段列表 accesstoken key
     **/
    public static final String OCEAN_QIANCHUAN_SEMPLE_AD_LOG_ACCOUNT_LIST = "ocean:qianchuan:semple:adlog:account:list";


    public static final String OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_ACCOUNT_LIST = "ocean:qianchuan:youjiaze:adlog:account:list";

    public static final String OCEAN_QIANCHUAN_BOXIN_AD_LOG_ACCOUNT_LIST = "ocean:qianchuan:boxin:adlog:account:list";




    public static final String OCEAN_QIANCHUAN_SEMPLE_AD_LOG_START_TIME = "ocean:qianchuan:semple:adlog:starttime";

    public static final String OCEAN_QIANCHUAN_SEMPLE_AD_LOG_END_TIME = "ocean:qianchuan:semple:adlog:endtime";

    public static final String OCEAN_QIANCHUAN_SEMPLE_AD_LOG_GEN_TYPE = "ocean:qianchuan:semple:adlog:gentype";

    public static final String OCEAN_AD_SEMPLE_AD_LOG_START_TIME = "ocean:ad:semple:adlog:starttime";

    public static final String OCEAN_AD_SEMPLE_AD_LOG_END_TIME = "ocean:ad:semple:adlog:endtime";

    public static final String OCEAN_AD_SEMPLE_AD_LOG_GEN_TYPE = "ocean:ad:semple:adlog:gentype";

    public static final String OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_START_TIME = "ocean:qianchuan:youjiaze:adlog:starttime";

    public static final String OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_END_TIME = "ocean:qianchuan:youjiaze:adlog:endtime";

    public static final String OCEAN_QIANCHUAN_YOUJIAZE_AD_LOG_GEN_TYPE = "ocean:qianchuan:youjiaze:adlog:gentype";

    public static final String OCEAN_AD_YOUJIAZE_AD_LOG_START_TIME = "ocean:ad:youjiaze:adlog:starttime";

    public static final String OCEAN_AD_YOUJIAZE_AD_LOG_END_TIME = "ocean:ad:youjiaze:adlog:endtime";

    public static final String OCEAN_AD_YOUJIAZE_AD_LOG_GEN_TYPE = "ocean:ad:youjiaze:adlog:gentype";


    public static final String OCEAN_QIANCHUAN_BOXIN_AD_LOG_GEN_TYPE = "ocean:qianchuan:boxin:adlog:gentype";

    public static final String OCEAN_AD_BOXIN_AD_LOG_START_TIME = "ocean:ad:boxin:adlog:starttime";

    public static final String OCEAN_AD_BOXIN_AD_LOG_END_TIME = "ocean:ad:boxin:adlog:endtime";

    public static final String OCEAN_AD_BOXIN_AD_LOG_GEN_TYPE = "ocean:ad:boxin:adlog:gentype";


    public static final String OCEAN_QIANCHUAN_BOXIN_AD_LOG_START_TIME = "ocean:qianchuan:boxin:adlog:starttime";

    public static final String OCEAN_QIANCHUAN_BOXIN_AD_LOG_END_TIME = "ocean:qianchuan:boxin:adlog:endtime";


    /** 飞书 星裴 访问 accesstoken**/
    public static final String FEISHU_SEMPLE_ACCESSTOKEN = "feishu:semple:accesstoken";


    /** 飞书 博芯 访问 accesstoken**/
    public static final String FEISHU_BOXIN_ACCESSTOKEN = "feishu:boxin:accesstoken";


    public static final String TRANS_ID_KEY="transfer:id:";


    /****/
    public static final String ADLOG_GEN_TYPE_EVERYDAY = "1";

    public static final String ADLOG_GEN_TYPE_TIMEFRAME = "2";



    /**
     * 转账资金类型 - 预付通用
     **/
    public static final String TRANSFER_PREPAY_GENERAL = "PREPAY_GENERAL";


    /**
     * 转账资金类型 - 预付品牌
     **/
    public static final String TRANSFER_PREPAY_BRAND = "PREPAY_BRAND";


    /**
     * 转账资金类型 - 预付竞价
     **/
    public static final String TRANSFER_PREPAY_BIDDING = "PREPAY_BIDDING";


    /**
     * 转账资金类型 - 授信通用
     **/
    public static final String TRANSFER_CREDIT_GENERAL = "CREDIT_GENERAL";


    /**
     * 转账资金类型 - 授信品牌
     **/
    public static final String TRANSFER_CREDIT_BRAND = "CREDIT_BRAND";


    /**
     * 转账资金类型 - 授信竞价
     **/
    public static final String TRANSFER_CREDIT_BIDDING = "CREDIT_BIDDING";


    /**
     * 星裴通用查询 媒介用户id
     **/
    public static final String SEMPLE_USER_ID = "1774328304093204";


    /**
     * 优嘉泽通用查询 媒介用户id
     **/
    public static final String YOUJIAZE_USER_ID = "1779959893422109";



    /**
     * 飞书机器人  星裴
     **/
    public static final String FEISHU_ROBOT_TYPE_SEMPLE="1";

    /**
     * 飞书机器人  博芯
     **/
    public static final String FEISHU_ROBOT_TYPE_BOXIN="2";

    /**
     * 指定的客户端
     **/
    public static final Map<String, String> proclientMap = new HashMap<String, String>() {
        {
            put("1", "星裴小助手");
            put("2", "小助手");
            put("3", "小助手");
        }
    };

    /**
     * 指定的客户端
     **/
    public static final Map<String, String> testclientMap = new HashMap<String, String>() {
        {
            put("1", "敖发明");
            put("2", "张望成");
        }
    };


    /** 配置类型 巨量广告**/
    public static final String AGENT_TYPE_OCEAN_AD = "OCEAN_AD";


    /** 配置类型 巨量千川**/
    public static final String AGENT_TYPE_OCEAN_QIANCHUAN = "OCEAN_QIANCHUAN";


    /** 配置类型 巨量广告**/
    public static final String AGENT_TYPE_TENCENT_AD = "TENCENT_AD";

    /** 配置类型 xbot机器人配置 **/
    public static final String AGENT_TYPE_OCEAN_WECHAT_ROBOT = "WECHAT_ROBOT";


    /** 一站式授权状态 已授权**/
    public static final String ONE_STOP_AUTH_STATUS_AUTHORIZED = "AUTHORIZED";

    /** 一站式授权状态 授权失败**/
    public static final String ONE_STOP_AUTH_STATUS_UNAUTHORIZED = "UNAUTHORIZED";

    /**消息平台  微信**/
    public static final String MESSAGE_PLATFORM_WECHAT = "WECHAT_MESSAGE";

    /**消息平台  飞书**/
    public static final String MESSAGE_PLATFORM_FEISHU = "FEISHU_MESSAGE";

    /** 资金池 品牌***/
    public static final String CASH_TYPE_BRAND = "1";

    /** 资金池 非品牌***/
    public static final String CASH_TYPE_NOBRAND = "0";




}

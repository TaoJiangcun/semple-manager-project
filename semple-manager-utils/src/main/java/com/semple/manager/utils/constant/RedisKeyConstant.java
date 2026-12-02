package com.semple.manager.utils.constant;

/**
 * packageName com.semple.manager.utils.constant
 *
 * @author feilong
 * @version JDK 8
 * @className RedisKeyConstant
 * @date 2024/7/18
 * @description TODO
 */

public class RedisKeyConstant {
    // 飞书app_access_token, 公司id
    public static final String FEISHU_APP_ACCESS_TOKEN_KEY = "feishu:app_access_token:%d";

    // 飞书user_access_token，公司id+用户id
    public static final String FEISHU_TOKEN_KEY = "feishu:user_access_token:%d:%s";
    // 飞书tenant_access_token 公司id
    public static final String FEISHU_TENANT_ACCESS_TOKEN_KEY = "feishu:tenant_access_token:%d";
    // 飞书事件回调key ,公司id+事假类型+事件id
    public static final String FEISHU_EVENT_CALLBACK_KEY = "feishu:event_callback:%d:%s:%s";

    // 飞书通讯录全量同步锁，公司id
    public static final String FEISHU_DIRECTORY_SYNC_LOCK_KEY = "feishu:directory_sync:lock:%d";

    // 飞书通讯录全量同步状态，公司id
    public static final String FEISHU_DIRECTORY_SYNC_STATUS_KEY = "feishu:directory_sync:status:%d";

    // 自研平台token,公司id+用户id
    public static final String PLATFORM_TOKEN_KEY_PC = "platform:token:%d:%s";

    public static final String PLATFORM_TOKEN_FS_KEY_PC = "platform:token:lark:%d:%s";

    public static final String PLATFORM_TOKEN_FS_KEY_MOBILE = "platform:token:lark:mobile:%d:%s";

    public static final String PLATFORM_TOKEN_KEY_MOBILE = "platform:token:mobile:%d:%s";

    //客户打款审核匹配成功记录 rediskey
    public static final String CUST_PAY_RECORD_APPROVE_SUCCESS_COUNT_KEY = "cust:pay:record:approve:success:count:";

    //客户打款审核匹配失败记录 rediskey
    public static final String CUST_PAY_RECORD_APPROVE_FAIL_COUNT_KEY = "cust:pay:record:approve:fail:count:";


    /**
     * 巨量广告 用户 accesstoken key 代理商id+授权用户id
     **/
    public static final String OCEAN_AD_ACCESS_TOKEN_KEY = "ocean:ad:accesstoken:%d:%s";


    /**
     * 巨量千川 用户 accesstoken key 代理商id+授权用户id
     **/
    public static final String OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY = "ocean:qianchuan:accesstoken:%d:%s";


    /**
     * 巨量广告账户更新锁 key
     **/
    public static final String OCEAN_AD_ACCOUNT_UPDATE_LOCK_KEY = "ocean:ad:account:update:local:%d";



    /**
     * 公司对应的代理商 +公司id
     **/
    public static final String CORPORATE_AGENTS_KEY = "corporate:agents:%s";

    /**
     * 公司对应的撕咬
     **/
    public static final String CORPORATE_PRIVATEKEY_KEY = "corporate:privateKey:%s";


    public static final String SERIAL_KEY = "serialNumber:%s";


    public static final String CUST_PAY_RECORD_KEY = "cust:pay:record:%s";

    public static final String PAY_ACCT_LIST = "PAY:ACCT:LIST";


    /***
     * 备款账户rediskey
     * @author aofaming
     * @date 2024/11/27 18:45
     * @param null

     */
    public static final String CUST_RESERVE_ACC = "cust:reserve:acct:%s";

    /**
     * 代理商资金账户锁
     */
    public static final String AGENT_RESERVE_ACC = "agent:reserve:acct:%s";

     /**
       * @author feilong
       * @description 巨量钱包同步锁
       */
    public static final String OceanWalletSync = "ocean:wallet:sync:%d";

     /**
       * @author feilong
       * @description 巨量同步时间统计
       */
    public static final String OceanWalletSyncTime = "ocean:wallet:sync:time:%s";

    /**
     * @author feilong
     * @description 腾讯钱包同步锁
     */
    public static final String TxWalletSync = "tx:wallet:sync:%d";

    /**
     * 小红书不达标提醒锁
     */
    public static final String XhsFailReminderLock = "xhs:fail:reminder:lock";

    /**
     * @author feilong
     * @description 巨量同步时间统计
     */
    public static final String TxWalletSyncTime = "tx:wallet:sync:time:%s";
    /**
     * 对私打款消息通知配置
     */
    public static final String CUST_PRIVATE_PAY_NOTIFY_CONFIG = "cust:private:notify_config";

    public static  final String IMPORT_XHS_ADVERTISER_ACCT_LOCK_KEY = "import:xhs:advertiser:acct:lock:%s";

    /**
     * 小红书 token KEY +小红书账号appID
     */
    public static final String XHS_AUTH_ACCESS_TOKEN_KEY = "xhs:auth:accessToken:%s";
    public static final String XHS_AUTH_REFRESH_ACCESS_TOKEN_KEY = "xhs:auth:refreshToken:%s";


    public static final String  WECHAT_XBOT_CHANGE_SECCESS_KEY = "wechat:xbot:change:success:%d";

    public static final String  WECHAT_XBOT_CHANGE_FAIL_KEY = "wechat:xbot:change:fail:%d";


    public static final String  WECHAT_XBOT_CHANGE_EXEC_STATUS_KEY = "wechat:xbot:change:exec:status:%d";



    public static final String WECHAT_XBOT_LIST_KEY = "wechat:xbot:config";

    public static final String  WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY = "wechat:xbot:change:fail:invite:room:%d:%d";

    public static final String  WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY = "wechat:xbot:change:fail:exit:room:%d:%d";


    public static final String  WECHAT_XBOT_CHANGE_TOTAL_NUM_KEY = "wechat:xbot:change:total:num:%d:%d";


    public static final String  WECHAT_XBOT_CHANGE_INDEX_NUM_KEY = "wechat:xbot:change:index:num:%d:%d";


    /**rpa充值rediskey**/
    public static final String WECHAT_RPA_RECHARGE_KEY = "wechat:rpa:recharge:%s";

    /**rpa退款rediskey**/
    public static final String WECHAT_RPA_REFUND_KEY = "wechat:rpa:refund:%s";


    public static final String WECHAT_RPA_TRAN_DONE_KEY = "wechat:rpa:tran:done:%s";


    public static final String HOT_MATERIAL_DERIVE_TASK_MSG_KEY = "hot:material:derive:task:msg:%s";


    /***代理商维度的视频***/
    public static final String HOT_MATERIAL_DERIVE_VIDEO_AGENT_KEY = "hot:material:derive:video:%d:%d";

    /***代理商 广告账户维度的视频***/
    public static final String HOT_MATERIAL_DERIVE_VIDEO_AGENT_ADV_KEY = "hot:material:derive:video:%d:%d:%s";

    /** 每分钟发送消息累计次数 redis key**/
    public static final String WX_MINUTE_MESSAGE_COUNT_KEY = "wx:minute:message:count:%s:%s";

    /** 当前群,当前分钟内是否发送 超过限制消息 redis key**/
    public static final String WX_MINUTE_SEND_OVER_LIMIT_MSG_KEY = "wx:minute:sendOoverLimitMsg:%s:%s";

    /**微信消息处理截止时间***/
    public static final String WX_MESSAGE_DEAL_DEADLINE_KEY = "wx:message:deal:deadline:%s";



    /** 腾讯应用授权token 通过代理商id获取 **/
    public static final String TX_ACCESS_TOKEN_KEY = "tx:access_token:%d";
    public static final String PERFORMANCE_REPORT_TIME_KEY = "performance:report:time:%d";

    public static final String PERFORMANCE_REPORT_SYN_KEY = "performance:report:flag:%d";
    public static final String PERFORMANCE_REPORT_SYN_TIME_KEY = "performance:report:time";
    /**发送账户余额不足预警消息 代理商+账户分类+日期**/
    public static final String SEND_BALANCE_WARN_KEY = "ocean:send:balance:warn:%s:%s:%s";

    /**发送钱包余额不足预警消息 代理商+业务线+日期**/
    public static final String SEND_BALANCE_WALLET_WARN_KEY = "ocean:send:wallet:balance:warn:%s:%s:%s";

    /** 筛选商机数据锁 */
    public static final String BUSINESS_REFRESH_LOCK_KEY = "business:refresh:lock";
    /** 筛选商机数据时间 */
    public static final String BUSINESS_REFRESH_TIME_KEY = "business:refresh:time";

    /** 巨量消耗报表同步任务全局锁，避免多个入口同时执行 syncData */
    public static final String OCEAN_CONSUME_REPORT_SYNC_LOCK_KEY = "ocean:consume:report:sync";

    /** 巨量消耗报表同步任务最新执行时间，记录最近一次执行到金额比较阶段的时间 */
    public static final String OCEAN_CONSUME_REPORT_LAST_SYNC_TIME_KEY = "ocean:consume:report:last-sync-time";


    /** 客户群微信消息key 实例id+群id+消息id **/
    public static final String WECHAT_MSG_KEY = "wechat:msg:%s:%s";

    /** 微信消息内容key 群id **/
    public static final String WECHAT_MSG_CONTENT_KEY = "wechat:msgContent:%s";




    /**
     * 巨量二代充值交易明细
     */
    public static final String OCEAN_SECONDARY_RECHARGE_TRANS_DETAIL_KEY = "ocean:secondary:recharge:trans:detail:%s";

    /**
     * 小红书二代充值交易明细
     */
    public static final String XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY = "xhs:secondary:recharge:trans:detail:%s";


    /**
     * 小红书二代批量充值批次交易明细
     */
    public static final String XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY = "xhs:secondary:batch:trans:detail:%s";


    /**
     * 腾讯二代充值交易明细
     */
    public static final String TX_SECONDARY_RECHARGE_TRANS_DETAIL_KEY = "tx:secondary:recharge:trans:detail:%s";


    /**
     * 巨量二代退款交易明细
     */
    public static final String OCEAN_SECONDARY_REFUND_TRANS_DETAIL_KEY = "ocean:secondary:refund:trans:detail:%s";


    /**
     * 小红书二代退款交易明细
     */
    public static final String XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY = "xhs:secondary:refund:trans:detail:%s";


    /**
     * 腾讯二代退款交易明细
     */
    public static final String TX_SECONDARY_REFUND_TRANS_DETAIL_KEY = "tx:secondary:refund:trans:detail:%s";


    /**
     * 巨量二代转账交易明细
     */
    public static final String OCEAN_SECONDARY_TRAN_TRANS_DETAIL_KEY = "ocean:secondary:tran:trans:detail:%s";


    /****
     * 巨量二代交易确认消息key
     */
    public static final String OCEAN_SECONDARY_CONFIRM_MSG_KEY = "ocean:secondary:confirmMsg:%s";



    /****
     * 腾讯二代交易确认消息key
     */
    public static final String TX_SECONDARY_CONFIRM_MSG_KEY = "tx:secondary:confirmMsg:%s";



    /****
     * 小红书二代交易确认消息key
     */
    public static final String XHS_SECONDARY_CONFIRM_MSG_KEY = "xhs:secondary:confirmMsg:%s";

    /** 小红书二代单笔继续交易上下文，使用订单 ID，与批次确认缓存隔离。 */
    public static final String XHS_SECONDARY_SINGLE_CONFIRM_MSG_KEY = "xhs:secondary:single:confirmMsg:%s";

    /***
     * 小红书二代交易更新卡片消息分布式锁key
     */
    public static final String XHS_UPDATE_CARD_MESSAGE_LOCK_KEY = "xhs:updateCardMessage:lock:%s";

    public static final String XHS_BATCH_CHANGE_STATUS_LOCK_KEY = "xhs:batchChangeStatus:lock:%s";
    public static final String XHS_CHANGE_STATUS_LOCK_KEY = "xhs:changeStatus:lock:%s";
    public static final String OCEAN_CHANGE_STATUS_LOCK_KEY = "ocean:changeStatus:lock:%s";
    public static final String OCEAN_UPDATE_CARD_MESSAGE_LOCK_KEY = "ocean:updateCardMessage:lock:%s";

    public static final String TX_UPDATE_CARD_MESSAGE_LOCK_KEY = "tx:updateCardMessage:lock:%s";

    public static final String TX_CHANGE_STATUS_LOCK_KEY = "tx:changeStatus:lock:%s";
    public static final String ACCOUNT_PENALTY_UPDATE_STATUS_LOCK_KEY = "account:penalty:updateStatus:lock:%s";
    public static final String RED_YELLOW_PENALTY_UPDATE_STATUS_LOCK_KEY = "red:yellow:penalty:updateStatus:lock:%s";


    /***
     * 飞书消息内容key
     */
    public static final String FEISHU_MESSAGE_CONTENT_KEY = "feishu:message:content:%s";

    /**
     * 对私利润系数
     */
    public static final String PRIVATE_PROFIT_COEFFICIENT_KEY = "private:profit:coefficient";

    public static final String CUST_PAY_RECORD_MAIL_ACCOUNT = "cust:pay:record:mailaccount:%s:%s";

    /**
     * 对公打款邮件监听 消息通知 记录id+企业id
     */
    public static final String FEISHU_MESSAGE_CORPORATEID_CONTENT_KEY = "feishu:message:corporateId:content:key:%s:%s";

    /**
     * 小红书群消息key
     */
    public static final String XHS_GROUP_MESSAGE_KEY= "xhs:group:message:%d";
}

package com.semple.manager.data.Constants;

import org.springframework.beans.factory.annotation.Value;

import java.util.Arrays;
import java.util.List;

/**
 * @ClassName DataConfig
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/23 11:18
 * @Version 1.0
 */
public class DataConstants {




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
     * 代理商类型： 云有
     **/
    public static final String AGENT_TYPE_YUNYOU = "yunyou";


    /**
     * 平台类型： 巨量
     **/
    public static final String PLATFORM_TYPE_OCEAN = "ocean";


    /**
     * 平台类型： 小红书
     **/
    public static final String PLATFORM_TYPE_XHS = "xhs";


    /**
     * 平台类型： 腾讯
     **/
    public static final String PLATFORM_TYPE_TX = "tx";


    /**
     * 生成类型  定时自动

     */
    public static final String  GENERATE_TYPE_AUTO = "1";


    /**
     * 生成类型  手动

     */
    public static final String  GENERATE_TYPE_MANUAL = "2";


    /**
     * 处理中

     */

    public static final Integer  GENERATE_TASK_PROCESSING = 1;

    /**
     * 处理成功

     */
    public static final Integer  GENERATE_TASK_DONE = 2;

    /**
     * 处理失败

     */
    public static final Integer  GENERATE_TASK_FAIL = 3;

    /**
     * 账户类型  ad

     */
    public static final String  ACCT_TYPE_AD = "ad";


    /**
     * 账户类型  ad

     */
    public static final String  ACCT_TYPE_QIANCHUAN = "qianchuan";



    public static final String  ACCT_TYPE_BENDITUI = "benditui";



    public static final String  ACCT_TYPE_JG = "jg";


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


    public static final String OCEAN_AD_YUNYOU_AD_LOG_ACCOUNT_LIST = "ocean:ad:yunyou:adlog:account:list";



    public static final String OCEAN_BENDITUI_SEMPLE_AD_LOG_ACCOUNT_LIST = "ocean:benditui:semple:adlog:account:list";


    public static final String OCEAN_BENDITUI_YOUJIAZE_AD_LOG_ACCOUNT_LIST = "ocean:benditui:youjiaze:adlog:account:list";


    public static final String OCEAN_BENDITUI_BOXIN_AD_LOG_ACCOUNT_LIST = "ocean:benditui:boxin:adlog:account:list";

    public static final String XHS_JG_LOG_ACCOUNT_LIST = "xhs:jg:adlog:account:list";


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

    /****/
    public static final String ADLOG_GEN_TYPE_EVERYDAY = "1";

    public static final String ADLOG_GEN_TYPE_TIMEFRAME = "2";


    public static final String XHS_AUTH_ACCESS_TOKEN_KEY = "ad";


    // 统计用户访问量日志 +时间+ userid +serverIp
    public static final String SQUID_LOG_USER_KEY="squid:logs:user:count:%s:%s:%s";

    // 统计用户访问页面list +serverIp + userid
    public static final String SQUID_LOG_USER_VIEW_PAGE_KEY="squid:logs:user:view:pages:%s:%s";


    // 小红书运营人员
    public static final List<String> XHS_OPERATERS = Arrays.asList("尚东昂",
            "赵翔",
            "彭涛 1",
            "黄华平",
            "周密",
            "高培琳",
            "王婷婷",
            "杨钱",
            "蹇艳丽",
            "周丹曦",
            "晏继祥",
            "曾雪航",
            "何亚冲",
            "唐靖鹏",
            "熊玉",
            "欧荣蕊",
            "xingpei0629",
            "刘佩",
            "郭可欣",
            "雷慧玲",
            "冯甜甜",
            "星裴- LSX",
            "张自力",
            "田雪娇-MJ自运营",
            "易璐",
            "王飞龙",
            "雷蕾",
            "德孚-渠道1",
            "王紫嫣",
            "张慧",
            "超级玩家",
            "沈喜",
            "张景",
            "伍丽",
            "黄琳",
            "刘静",
            "陈雪婉",
            "吐合塔西古丽·玉苏甫",
            "熊静怡",
            "刘锦心",
            "尹荣",
            "史若彤",
            "吕倩-xp",
            "王梦琴",
            "葛雯",
            "马舒林",
            "杨紫纯",
            "高琼",
            "敖发明",
            "张驰",
            "杨坤玉",
            "万紫娟",
            "梁迪",
            "熊雨婷",
            "曾哲文",
            "李宇",
            "马冰冰",
            "许柔",
            "唐思仪",
            "内容运营-陈贝",
            "杨杏",
            "陈朝朝",
            "肖梦泽",
            "金洁",
            "王可",
            "耿娇娇",
            "吴迪",
            "尹丽媛",
            "张慧敏",
            "孟歆雯",
            "黄进-商务",
            "祈",
            "陈格",
            "张望成",
            "德孚文化1",
            "王欣",
            "潘立豪",
            "文佳雨",
            "二代德孚",
            "二代朵朵",
            "二代优嘉泽",
            "二代零号",
            "幕乾",
            "二代广宣",
            "二代云硕",
            "君荣",
            "二代博芯",
            "二代登峰人",
            "Dr.dre");
}

package com.semple.manager.base.constants;

/**
 * @ClassName BaseConstant
 * @Description 基础常量类
 * @Author aofaming
 * @Date 2024/7/12 15:05
 * @Version 1.0
 */
public class BaseConstant {


    //菜单类型   目录
    public static final String MENU_TYPE_M = "M";


    //菜单类型  菜单
    public static final String MENU_TYPE_C = "C";


    //菜单类型  功能
    public static final String MENU_TYPE_F = "F";


    //超级管理员id
    public static final Long ADMIN_ROLE_ID = 1L;

    public static final String ADMIN_ROLE_ROLE_KEY = "admin";


    //菜单根id
    public static final Long MENU_ROOT_ID = 1L;


    //本人创建
    public static final Integer DATASCOPE_OWN = 1;

    //本人及下属创建
    public static final Integer DATASCOPE_OWN_AND_SUBORDINATE = 2;

    //所有人创建
    public static final Integer DATASCOPE_ALL = 3;

    //无权限
    public static final Integer DATASCOPE_NO_AUTH = 0;


    /**
     * 记录状态 ，1 可用
     **/
    public static final Integer ENABLE = 1;

    /**
     * 记录状态 ，0  不可用
     **/
    public static final Integer DISABLE = 0;


    /**
     * 待审核
     ***/
    public static final String PAYRECORD_APPROVE_STATUS_PENDING = "1";

    /**
     * 已审核
     ***/
    public static final String PAYRECORD_APPROVE_STATUS_APPROVED = "2";


    /**
     * 已认领
     ***/
    public static final String PAYRECORD_CLAIM_STATUS_CLAIMED = "1";

    /**
     * 未认领
     ***/
    public static final String PAYRECORD_CLAIM_STATUS_UNCLAIM = "2";


    /**
     * 审核记录 处理中
     ***/
    public static final String MATCH_STATUS_DEALING = "1";

    /**
     * 审核记录 已完成
     ***/
    public static final String MATCH_STATUS_COMPLETED = "2";


    /**
     * 打款记录类型 手动添加
     ***/
    public static final String PAYRECORD_TYPE_MANUAL = "1";

    /**
     * 打款记录类型 邮件推送
     ***/
    public static final String PAYRECORD_TYPE_MAIL = "2";

    /**
     * 业务类型  对公
     ***/
    public static final String BUSINESS_TYPE_BUSINESS = "BUSINESS_TO_BUSINESS";

    /**
     * 业务类型  对私
     ***/
    public static final String BUSINESS_TYPE_CONSUMER = "BUSINESS_TO_CONSUMER";


    /**
     * 审批状态 待审批
     **/
    public static final String APPROVAL_STATUS_PENDING = "0";

    /**
     * 审批状态 通过
     **/
    public static final String APPROVAL_STATUS_PASS = "1";

    /**
     * 审批状态 拒绝
     **/
    public static final String APPROVAL_STATUS_REFUSE = "2";


    /** 配置类型 巨量广告**/
    public static final String AGENT_TYPE_OCEAN_AD = "OCEAN_AD";


    /** 配置类型 巨量千川**/
    public static final String AGENT_TYPE_OCEAN_QIANCHUAN = "OCEAN_QIANCHUAN";


    //数据权限根据客户负责人过滤
    public static final String DATA_SCOPE_FILED_RESPONS = "responsId";

    //数据权限根据创建人过滤
    public static final String DATA_SCOPE_FILED_CREATEBY = "createBy";

    //开户行 所属银行 招商
    public static final String OPENING_BANK_CODE_CMBC = "01";

    //开户行 所属银行 工商
    public static final String OPENING_BANK_CODE_CNBC = "02";

    //开户行 所属银行 旭银通
    public static final String OPENING_BANK_CODE_XYT = "03";


    //开户行 所属银行 其他
    public static final String OPENING_BANK_CODE_OTHER = "04";


    //数据权限根据负责人过滤
    public static final String DATA_SCOPE_FILED_HEAD = "head";

    //数据权限根据负责人及商务过滤
    public static final String DATA_SCOPE_FILED_RESPONS_BUSINESS = "responsId_business";





    // 结算方式 消耗
    public static final String SETTLE_CALCULATE_TYPE_COST= "1";

    // 结算方式  消耗加服务费
    public static final String SETTLE_CALCULATE_TYPE_COST_ADD_SERVICEFEES= "2";


    // 运营结算添加方式 提交
    public static final String SETTLE_ADD_TYPE_SUBMIT= "1";


    // 运营结算添加方式 草稿
    public static final String SETTLE_ADD_TYPE_DRAFT= "2";


    // 转账类型  转出
    public static final Integer TRANSFER_TYPE_OUT = 1;

    // 转账类型  转入
    public static final Integer TRANSFER_TYPE_IN = 2;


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
     * 对私利润系数
     */
    public static final String PRIVATE_PROFIT_COEFFICIENT = "0.965";
}

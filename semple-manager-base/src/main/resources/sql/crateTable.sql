create table if not exists acct_type_class_info
(
    id                   bigint auto_increment
        primary key,
    platform_id          varchar(64)                           not null comment '平台id',
    acct_type_class_name varchar(20)                           not null comment '账户分类类型名称',
    deleted              int         default 1                 not null,
    create_by            varchar(64) default '1'               not null,
    create_time          datetime    default CURRENT_TIMESTAMP not null,
    update_by            varchar(64) default '1'               not null,
    update_time          datetime    default CURRENT_TIMESTAMP not null
)
    comment '账户分类类型表';

create table if not exists acct_type_info
(
    id                 bigint auto_increment comment 'id'
        primary key,
    acct_type_name     varchar(50)                           null comment '账户分类名称',
    acct_id            varchar(30)                           not null comment '账户id',
    acct_class_type_id bigint                                not null comment '账户分类类型',
    agent_id           bigint                                not null comment '代理商',
    deleted            int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by          varchar(64) default '1'               null comment '创建人',
    create_time        datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by          varchar(64) default '1'               null comment '更新人',
    update_time        datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '账户分类' charset = utf8mb4;

create table if not exists acct_type_rule_info
(
    id                       bigint auto_increment
        primary key,
    acct_type_id             bigint                                   not null comment '账户分类id',
    rule_name                varchar(20)                              not null comment '规则名称',
    effective_status_code    varchar(30) default 'PENDING_ACTIVATION' not null comment '生效状态码',
    immediate_effective_code varchar(30)                              null comment '生效类型码',
    effective_time           datetime                                 null comment '生效时间',
    end_time                 datetime                                 null comment '失效时间',
    deleted                  int         default 1                    not null,
    create_by                varchar(64) default '1'                  not null,
    create_time              datetime    default CURRENT_TIMESTAMP    not null,
    update_by                varchar(64)                              null,
    update_time              datetime    default CURRENT_TIMESTAMP    null on update CURRENT_TIMESTAMP
)
    comment '账户分类规则表';

create table if not exists advertiser_acct_info
(
    id                   bigint auto_increment comment 'id'
        primary key,
    cust_id              varchar(50)                           null comment '所属客户',
    advertiser_name      varchar(100)                          null comment '账户名称',
    advertiser_subject   varchar(100)                          null comment '账户主体',
    advertiser_id        bigint                                null comment '账户id',
    plaftorm_id          varchar(50)                           null comment '运营平台',
    agent_id             bigint                                null comment '代理商',
    acct_type_id         bigint                                null comment '账户分类',
    system_tag_id        bigint                                null comment '系统标签',
    distribution_mode_id bigint                                null comment '投放形式',
    first_industry_id    bigint                                null comment '一级分类',
    second_industry_id   bigint                                null comment '二级分类',
    acct_status          int         default 1                 null comment '账户状态 1，启用 2，禁用',
    deleted              int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by            varchar(50) default '1'               null comment '创建人',
    create_time          datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by            varchar(50) default '1'               null comment '更新人',
    update_time          datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '广告账户表' charset = utf8mb4;

create table if not exists agent_config_info
(
    id               bigint auto_increment
        primary key,
    agent_id         bigint                                not null comment '代理商id',
    config_type_code varchar(30)                           not null comment '配置类型',
    config           text                                  not null comment '配置信息',
    deleted          int         default 1                 not null,
    create_by        varchar(64) default '1'               not null,
    create_time      datetime    default CURRENT_TIMESTAMP not null,
    update_by        varchar(64) default '1'               not null,
    update_time      datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '代理商配置信息表';

create table if not exists agent_info
(
    id           bigint auto_increment comment 'id'
        primary key,
    agent_name   varchar(100)                          null comment '代理商全称',
    corporate_id bigint                                not null comment '公司id',
    platform_id  varchar(64)                           null comment '营销平台',
    respon_id    varchar(64)                           null comment '平台负责人',
    deleted      int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by    varchar(50) default '1'               null comment '创建人',
    create_time  datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by    varchar(50) default '1'               null comment '更新人',
    update_time  datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '代理商表' charset = utf8mb4;

create table if not exists apply_advertiser
(
    id            bigint auto_increment comment 'id'
        primary key,
    advertiser_id bigint                                null comment '广告账户id',
    apply_id      bigint                                null comment '开户申请id',
    deleted       int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by     varchar(50) default '1'               null comment '创建人',
    create_time   datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by     varchar(50) default '1'               null comment '更新人',
    update_time   datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '开户申请广告账户关联表' charset = utf8mb4;

create table if not exists approval_match_fail_record
(
    id                bigint auto_increment comment 'id'
        primary key,
    approval_id       bigint                                not null comment '打款审核id',
    pay_acct_name     varchar(100)                          not null comment '打款账户名称',
    pay_acct_no       varchar(50)                           not null comment '打款账户账号',
    collect_acct_name varchar(100)                          null comment '收款账户名称',
    collect_acct_no   varchar(50)                           null comment '收款账号',
    pay_amount        decimal(14, 2)                        null comment '打款金额 ',
    received_time     datetime                              null comment '到账时间',
    deleted           int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by         varchar(50) default '1'               null comment '创建人',
    create_time       datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by         varchar(50) default '1'               null comment '更新人',
    update_time       datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '客户对公打款审核失败记录';

create table if not exists approval_template
(
    id               bigint auto_increment
        primary key,
    corporate_id     bigint                                not null comment '公司id',
    approval_type_id bigint                                not null comment '审批类型code',
    template_name    varchar(30)                           not null comment '模版名称',
    template_code    varchar(64)                           not null comment '模版id',
    form             text                                  null comment '空间信息',
    deleted          int         default 1                 not null,
    create_by        varchar(64) default '1'               not null,
    create_time      datetime    default CURRENT_TIMESTAMP not null,
    update_by        varchar(64) default '1'               not null,
    update_time      datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '审批模版';

create table if not exists approval_type
(
    id                 bigint auto_increment
        primary key,
    approval_type_name varchar(30)                           null comment '审批类型名',
    form               text                                  null comment '控件信息',
    deleted            int         default 1                 not null,
    create_by          varchar(64) default '1'               not null,
    create_time        datetime    default CURRENT_TIMESTAMP not null,
    update_by          varchar(64) default '1'               not null,
    update_time        datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '审批类型';

create table if not exists corporate
(
    id                     bigint auto_increment
        primary key,
    corporate_name         varchar(50)                           not null comment '公司名称',
    corporate_abbreviation varchar(10)                           null comment '公司简称',
    deleted                int         default 1                 not null,
    version                int         default 0                 not null,
    create_by              varchar(64) default '1'               not null,
    create_time            datetime    default CURRENT_TIMESTAMP not null,
    update_by              varchar(64) default '1'               not null,
    update_time            datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '公司表' collate = utf8mb4_bin;

create table if not exists corporate_config
(
    id                       bigint auto_increment
        primary key,
    corporate_config_type_id bigint                                not null comment '公司配置类型',
    corporate_id             bigint                                null comment '关联公司Id',
    config                   text                                  not null comment '配置信息',
    deleted                  int         default 1                 not null,
    version                  int         default 0                 not null,
    create_by                varchar(64) default '1'               null,
    create_time              datetime    default (now())           not null,
    update_by                varchar(64) default '1'               null,
    update_time              datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '公司配置信息表' collate = utf8mb4_bin;

create table if not exists corporate_config_type
(
    id                    bigint auto_increment
        primary key,
    corporate_config_name varchar(20)                           not null comment '配置名称',
    deleted               int         default 1                 not null comment '状态 1.正常 0.删除',
    version               int         default 0                 not null,
    create_by             varchar(64) default '1'               null,
    create_time           datetime    default (now())           not null,
    update_by             varchar(64) default '1'               null,
    update_time           datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP
)
    comment '公司配置类型' collate = utf8mb4_bin;

create table if not exists customer_group_info
(
    id                    bigint auto_increment
        primary key,
    cust_id               varchar(50)                           null comment '客户id',
    message_platform_code varchar(30)                           not null comment '消息平台id',
    group_name            varchar(50)                           null comment '群名称',
    group_id              varchar(60)                           null comment '群id',
    client_id             int                                   null,
    deleted               int         default 1                 not null comment '逻辑删除 1.正常  0.删除',
    create_by             varchar(64) default '1'               not null comment '创建人',
    create_time           datetime    default CURRENT_TIMESTAMP not null,
    update_by             varchar(64) default '1'               not null,
    update_time           datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '客户群信息表' collate = utf8mb4_bin;

create table if not exists customer_info
(
    id                varchar(50)                           not null
        primary key,
    cust_name         varchar(50)                           not null comment '客户名称',
    cust_type_code    varchar(30)                           not null,
    liaison           varchar(50)                           null comment '客户联系人',
    phone             varchar(20)                           not null comment '客户联系电话',
    payment_type_code varchar(30)                           not null comment '打款类型',
    business_id       varchar(64)                           null comment '客户商务',
    respons_id        varchar(64)                           not null comment '客户负责人',
    medium_id         varchar(64)                           not null comment '客户媒介',
    agent_id          bigint                                null comment '代理商id',
    version           int         default 0                 not null comment '乐观锁',
    deleted           int         default 1                 not null comment '逻辑删除 1.正常  0.删除',
    create_by         varchar(64) default '1'               not null comment '创建人',
    create_time       datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by         varchar(64) default '1'               not null comment 'varchar',
    update_time       datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '客户信息表' collate = utf8mb4_bin;

create table if not exists customer_pay_acct
(
    id              bigint auto_increment comment '打款账户id'
        primary key,
    cust_id         varchar(50)                           not null comment '所属客户',
    reserve_fund_id varchar(50)                           null comment '所属备款账户',
    business_type   varchar(30)                           null comment '打款账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_BUSINESS对私',
    name            varchar(50)                           null comment '打款账户名称',
    bank_no         varchar(50)                           null comment '银行卡卡号',
    bank_name       varchar(50)                           null comment '开户行',
    bank_code       varchar(50)                           null comment '开户行行号',
    deleted         int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by       varchar(64) default '1'               null comment '创建人',
    create_time     datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by       varchar(64) default '1'               null comment '更新人',
    update_time     datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '客户打款账户';

create table if not exists customer_pay_record
(
    id                varchar(50)                           not null comment 'id'
        primary key,
    cust_id           varchar(50)                           null comment '所属客户id',
    pay_acct_name     varchar(100)                          not null comment '打款账户名称',
    pay_acct_no       varchar(50)                           null comment '打款账户账号',
    collect_acct_name varchar(100)                          null comment '收款账户名称',
    collect_acct_no   varchar(50)                           null comment '收款账号',
    pay_amount        decimal(14, 2)                        null comment '打款金额',
    reserve_fund_id   varchar(50)                           null comment '所属备款账户id',
    received_time     datetime                              null comment '到账时间',
    approval_status   char                                  null comment '审核状态 1 待审核，2已审核 ',
    claim_status      char                                  null comment '认领状态 1 已认领，2 未认领 ',
    record_type       char                                  null comment '类型 1 手动补录，2 邮件推送 ',
    claim_time        datetime                              null comment '认领时间 ',
    claim_by          varchar(50)                           null comment '认领人',
    pay_screenshot    varchar(200)                          null comment '打款截图 ',
    deleted           int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by         varchar(64) default '1'               null comment '创建人',
    create_time       datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by         varchar(64) default '1'               null comment '更新人',
    update_time       datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '客户对公打款记录';

create table if not exists customer_reserve_acct
(
    id            varchar(50)                              not null comment '备款账户id'
        primary key,
    cust_id       varchar(50)                              not null comment '所属客户',
    name          varchar(50)                              null comment '备款账户名称',
    total_amount  decimal(14, 2)                           null comment '备款账户总金额',
    frozen_amount decimal(14, 2) default 0.00              not null comment '备款账户冻结金额',
    business_type varchar(30)                              null comment '打款账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_BUSINESS对私',
    version       int            default 0                 not null comment '版本号',
    deleted       int            default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by     varchar(64)    default '1'               null comment '创建人',
    create_time   datetime       default CURRENT_TIMESTAMP null comment '创建时间',
    update_by     varchar(64)    default '1'               null comment '更新人',
    update_time   datetime       default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '客户备款账户';

create table if not exists customer_reserve_acct_tran_detail
(
    id              bigint auto_increment comment '交易明细id'
        primary key,
    reserve_fund_id varchar(50)                           not null comment '所属备款账户id',
    tran_type       varchar(20)                           null comment '交易类型 TRAN_TYPE_INIT 初始化 TRAN_TYPE_MANUAL 手动',
    tran_amount     decimal(14, 2)                        null comment '交易金额',
    tran_symbol     char                                  null comment '符号 + 或 -',
    total_amount    decimal(14, 2)                        null comment '备款账户即时总金额',
    tran_no         varchar(30)                           null comment '交易编号',
    deleted         int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by       varchar(64) default '1'               null comment '创建人',
    create_time     datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by       varchar(64) default '1'               null comment '更新人',
    update_time     datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '客户备款账户交易明细';

create table if not exists distribution_mode
(
    id                     bigint auto_increment
        primary key,
    acct_type_id           bigint                                not null comment '账户分类id',
    distribution_mode_name varchar(20)                           not null comment '投放形式名称',
    deleted                int         default 1                 not null,
    create_by              varchar(64) default '1'               not null,
    create_time            datetime    default CURRENT_TIMESTAMP not null,
    update_by              varchar(64) default '1'               not null,
    update_time            datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '投放形式' collate = utf8mb4_bin;

create table if not exists industry_class_info
(
    id                  bigint auto_increment comment 'id'
        primary key,
    industry_class_name varchar(50)                           null comment '行业分类名称',
    acct_type_rule_id   int                                   not null comment '账户分类规则id',
    deleted             int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by           varchar(64) default '1'               null comment '创建人',
    create_time         datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by           varchar(64) default '1'               null comment '更新人',
    update_time         datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '行业分类表' charset = utf8mb4;

create table if not exists industry_class_rule_info
(
    id                   bigint auto_increment
        primary key,
    first_industry_id    int                                   null comment '一级行业id',
    second_industry_id   bigint                                null,
    distribution_mode_id bigint                                null comment '投放形式',
    industry_class_id    bigint                                not null comment '行业分类id',
    deleted              int         default 1                 not null,
    create_by            varchar(64) default '1'               not null,
    create_time          datetime    default CURRENT_TIMESTAMP not null,
    update_by            varchar(64) default '1'               not null,
    update_time          datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '行业分类规则';

create table if not exists kuaishou_acct_apply
(
    id                  bigint auto_increment comment 'id'
        primary key,
    approval_id         varchar(30)                           null comment '审批id',
    approval_status     varchar(30)                           null comment '审批状态 1.',
    cust_id             varchar(50)                           null comment '所属客户',
    respons_id          varchar(64)                           null comment '客户负责人',
    respons_dept_id     varchar(30)                           null comment '客户负责人部门',
    medium_id           varchar(30)                           null comment '开户媒介',
    agent_code          varchar(10)                           null comment '代理商',
    platform_code       varchar(10)                           null comment '营销平台',
    acct_type_code      varchar(10)                           null comment '账户分类',
    ks_id               varchar(30)                           null comment '快手id',
    ks_phone            varchar(20)                           null comment '快手绑定手机号',
    shop_url            varchar(30)                           null comment '小店链接',
    good_url            varchar(30)                           null comment '商品链接',
    business_license    varchar(30)                           null comment '营业执照',
    trademark_register  varchar(30)                           null comment '商标注册证',
    trademark_auth_book varchar(30)                           null comment '商标授权书',
    public_auth_info    varchar(30)                           null comment '对公认证信息',
    cert_no             varchar(30)                           null comment '身份证号',
    cert_positive       varchar(20)                           null comment '省份证正面',
    cert_opposite       varchar(30)                           null comment '省份证反面',
    legal_person_name   varchar(30)                           null comment '法人名称',
    bank_info           varchar(30)                           null comment '银行及支行信息',
    bank_no             varchar(30)                           null comment '银行账号',
    deleted             int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by           varchar(64) default '1'               null comment '创建人',
    create_time         datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by           varchar(64) default '1'               null comment '更新人',
    update_time         datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '快手开户申请表' charset = utf8mb4;

create table if not exists littleredbook_acct_apply
(
    id              bigint auto_increment comment 'id'
        primary key,
    approval_id     varchar(30)                           null comment '审批id',
    approval_status varchar(30)                           null comment '审批状态',
    cust_id         varchar(50)                           null comment '所属客户',
    respons_id      varchar(64)                           null comment '客户负责人',
    respons_dept_id varchar(64)                           null comment '客户负责人部门',
    platform_code   varchar(30)                           null comment '营销平台',
    agent_code      varchar(10)                           null comment '代理商',
    medium_id       varchar(64)                           null comment '开户媒介',
    acct_info       varchar(30)                           null comment '开户信息',
    acct_subject    varchar(30)                           null comment '开户主体',
    acct_name       varchar(20)                           null comment '小红书账户名称',
    email           varchar(20)                           null comment '开户邮件',
    son_acct_name   varchar(20)                           null comment '子账号名称',
    screenshot      varchar(30)                           null comment '截图',
    deleted         int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by       varchar(64) default '1'               null comment '创建人',
    create_time     datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by       varchar(64) default '1'               null comment '更新人',
    update_time     datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '小红书开户申请表' charset = utf8mb4;

create table if not exists message_group_info
(
    id              bigint auto_increment
        primary key,
    corporate_id    bigint                                not null comment '公司id',
    message_type_id int                                   null comment '消息类型id',
    group_id        varchar(64)                           not null comment '群id',
    group_name      varchar(30)                           null,
    deleted         int         default 1                 not null,
    create_time     datetime    default CURRENT_TIMESTAMP null,
    create_by       varchar(64) default '1'               not null,
    update_time     datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    update_by       varchar(64) default '1'               not null
)
    comment '群消息绑定信息' collate = utf8mb4_bin;

create table if not exists message_platform
(
    id          bigint auto_increment
        primary key,
    name        varchar(10)                           null comment '类型名称',
    version     int         default 0                 not null comment '乐观锁',
    deleted     int         default 1                 not null comment '逻辑删除 1.正常  0.删除',
    create_by   varchar(64) default '1'               not null comment '创建人',
    create_time datetime    default CURRENT_TIMESTAMP null,
    update_by   varchar(64) default '1'               not null,
    update_time datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '消息平台表';

create table if not exists message_type
(
    id                bigint auto_increment
        primary key,
    message_type_name varchar(30)                           not null comment '消息类型名称',
    deleted           int         default 1                 not null,
    create_time       datetime    default CURRENT_TIMESTAMP not null,
    create_by         varchar(64) default '2'               not null,
    update_time       datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    update_by         varchar(64) default '1'               not null
)
    comment '消息类型';

create table if not exists ocean_acct_apply
(
    id                     bigint auto_increment comment 'id'
        primary key,
    approvaler             varchar(64)                           null comment '审批人',
    approval_status        char                                  null comment '审批状态 1，通过 2，拒绝',
    cust_id                varchar(50)                           null comment '所属客户',
    medium_id              varchar(64)                           null comment '开户媒介',
    agent_id               bigint                                null comment '代理商id',
    acct_type_id           bigint                                null comment '账户分类',
    system_tag_id          bigint                                null comment '系统标签',
    acct_subject           varchar(50)                           null comment '开户主体',
    shop_id                varchar(50)                           null comment '店铺id',
    shop_name              varchar(100)                          null comment '店铺名称',
    public_validate_method char                                  null comment '对公验证方式 1.给客户打款 2. 人脸识别 3.关联验证 4.一键复用 5.客户给平台打款',
    acct_industry          varchar(30)                           null comment '开户行业',
    put_content            varchar(100)                          null comment '投放内容',
    legal_person_phone     varchar(30)                           null comment '法人电话',
    acct_email             varchar(30)                           null comment '开户邮件',
    remark                 varchar(30)                           null comment '备注',
    deleted                int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by              varchar(64) default '1'               null comment '创建人',
    create_time            datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by              varchar(64) default '1'               null comment '更新人',
    update_time            datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '巨量开户开户申请表' charset = utf8mb4;

create table if not exists ocean_acct_apply_files
(
    id          bigint auto_increment comment 'id'
        primary key,
    apply_id    bigint                                null comment '开户申请id',
    type        char                                  null comment '类型，1开户资质，2行业资质',
    file_url    varchar(200)                          null comment '文件地址',
    deleted     int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by   varchar(64) default '1'               null comment '创建人',
    create_time datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by   varchar(64) default '1'               null comment '更新人',
    update_time datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '巨量开户开户关联文件' charset = utf8mb4;

create table if not exists ocean_industry_info
(
    id                   bigint auto_increment
        primary key,
    open_industry_id     varchar(32)                           null comment '第三方行业id',
    industry_name        varchar(40)                           null comment '行业名称',
    pid                  bigint      default 0                 not null,
    deleted              int         default 1                 not null,
    create_by            varchar(64) default '1'               not null,
    create_time          datetime    default CURRENT_TIMESTAMP not null,
    update_by            varchar(64) default '1'               not null,
    update_time          datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '巨量行业' collate = utf8mb4_bin;

create table if not exists one_stop_auth_info
(
    id               bigint auto_increment
        primary key,
    agent_id         bigint                                not null comment '代理商',
    auth_type_code   varchar(30)                           not null comment '授权类型',
    auth_account     varchar(30)                           not null comment '授权账户',
    account_owner    varchar(64)                           null comment '账号所属人',
    auth_status_code varchar(30)                           not null comment '授权状态',
    deleted          int         default 1                 not null,
    create_by        varchar(64) default '1'               null,
    create_time      datetime    default CURRENT_TIMESTAMP not null,
    update_by        varchar(64) default '1'               not null,
    update_time      datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '一站式授权' collate = utf8mb4_bin;

create table if not exists pay_record_approval
(
    id                  bigint auto_increment comment 'id'
        primary key,
    uploader            varchar(64)                           not null comment '上传人用户id',
    upload_time         datetime                              not null comment '上传时间',
    file_name           varchar(50)                           null comment '上传文件名称',
    received_starttime  datetime                              null comment '到账开始时间',
    received_endtime    datetime                              null comment '到账结束时间 ',
    match_status        char                                  null comment '匹配状态 1 处理中，2 已完成',
    match_success_count int         default 0                 null comment '匹配成功数量 ',
    match_fail_count    int         default 0                 null comment '匹配失败数量 ',
    deleted             int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by           varchar(64) default '1'               null comment '创建人',
    create_time         datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by           varchar(64) default '1'               null comment '更新人',
    update_time         datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '客户对公打款审核记录';

create table if not exists platform_info
(
    id            varchar(64)                           not null comment 'id'
        primary key,
    platform_name varchar(50)                           null comment '平台名称',
    deleted       int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by     varchar(64) default '1'               null comment '创建人',
    create_time   datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by     varchar(64) default '1'               null comment '更新人',
    update_time   datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '营销平台表' charset = utf8mb4;

create table if not exists platform_transfer
(
    id                 varchar(32)                        not null comment '主键'
        primary key,
    tran_id            varchar(32)                        null comment '交易id',
    advertiser_id      varchar(32)                        null comment '广告账户id',
    platform           varchar(50)                        null comment '营销平台',
    platform_id        varchar(20)                        null comment '营销平台id',
    agent              varchar(50)                        null comment '代理商',
    agent_id           varchar(20)                        null comment '代理商id',
    account_class      varchar(50)                        null comment '账户分类',
    account_class_id   varchar(20)                        null comment '账户分类id',
    industry_class     varchar(30)                        null comment '行业分类',
    industry_class_id  varchar(20)                        null comment '行业分类id',
    system_tag         varchar(30)                        null comment '系统标签',
    cust_id            varchar(32)                        null comment '所属客户',
    reserve_fund       varchar(30)                        null comment '备款账户',
    pre_return_amount  decimal(24, 4)                     null comment '返点前金额',
    post_return_amount decimal(24, 4)                     null comment '返点后金额',
    return_point       decimal(24, 4)                     null comment '返点',
    return_point_type  varchar(30)                        null comment '返点类型',
    tran_time          datetime                           null comment '交易时间',
    tran_type          varchar(90)                        null comment '1.转出，2.转入，3.充值，4.退款',
    tran_status        varchar(90)                        null comment '交易状态',
    reason             varchar(100)                       null comment '失败原因',
    tran_voucher       varchar(200)                       null,
    medium_name        varchar(50)                        null comment '媒介名称',
    medium_id          varchar(64)                        null comment '媒介ID',
    phone              varchar(30)                        null comment '媒介手机号',
    create_time        datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time        datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '修改时间',
    status             char                               not null comment '记录状态 0 不可用，1 可用',
    advertiser_name    varchar(100)                       null comment '代理商名称'
)
    comment '平台转账交易';

create table if not exists platform_transfer_detail
(
    id                 varchar(32)                        not null comment '主键'
        primary key,
    platform_tran_id   varchar(32)                        null comment '平台转账交易id',
    tran_out_id        varchar(32)                        null comment '转出或者退款关联id',
    reserve_fund_id    varchar(30)                        null comment '备款账户',
    pre_return_amount  decimal(24, 4)                     null comment '返点前金额',
    post_return_amount decimal(24, 4)                     null comment '返点后金额',
    return_point       decimal(24, 4)                     null comment '返点',
    return_point_type  varchar(30)                        null comment '返点类型',
    creater            varchar(30)                        null comment '创建人',
    updater            varchar(30)                        null comment '更新人',
    create_time        datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time        datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '修改时间',
    status             char                               not null comment '记录状态 0 不可用，1 可用'
)
    comment '平台转账交易明细表';

create table if not exists rebate_info
(
    id                    bigint auto_increment primary key,
    cust_id               varchar(50)                             not null comment '所属客户',
    agent_id              bigint                                  not null comment '代理商',
    acct_type_id          bigint                                  not null comment '账户分类id',
    industry_type_id      bigint                                  not null comment '行业分类id',
    system_tag_id         bigint                                  not null comment '系统标签id',
    public_policy         decimal(3, 1) default 0.0               not null comment '对公政策',
    public_after          decimal(3, 1) default 0.0               null comment '对公后返',
    private_policy        decimal(3, 1) default 0.0               null comment '对私政策',
    private_after         decimal(3, 1) default 0.0               null comment '对私后返',
    rebate_type_id        bigint                                  not null comment '返点类型',
    effective_status_code varchar(30)   default 'xxxxx'           not null comment '生效状态',
    effective_time        datetime                                null comment '生效时间',
    end_time              datetime                                null comment '结束时间',
    deleted               int           default 1                 not null comment '逻辑删除  1.正常 0.删除',
    create_by             varchar(64)   default '1'               not null comment '创建人',
    create_time           datetime      default CURRENT_TIMESTAMP not null,
    update_by             varchar(64)   default '1'               not null,
    update_time           datetime      default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP
)
    comment '返点信息表' collate = utf8mb4_bin;

create table if not exists rebate_insert_approval
(
    id                   bigint auto_increment primary key,
    corporate_id         bigint                                not null comment '公司id',
    cust_id              varchar(64)                           not null comment '客户id',
    effective_type       int                                   null comment '1.立即生效，2.指定时间',
    effective_time       datetime                              null,
    approval_code        varchar(64)                           not null comment '审批Code,来源飞书审批',
    applicant_id         varchar(64)                           null comment '申请人',
    approval_status_code varchar(30)                           not null comment '审批状态',
    deleted              int         default 1                 not null,
    create_by            varchar(64) default '1'               not null,
    create_time          datetime    default CURRENT_TIMESTAMP not null,
    update_by            varchar(64)                           null,
    update_time          datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '新增' collate = utf8mb4_bin;

create table if not exists rebate_insert_approval_detail
(
    id                        bigint auto_increment
        primary key,
    rebate_insert_approval_id bigint                                  not null comment '新增审批id',
    agent_id                  bigint                                  not null comment '代理商',
    acct_type_id              bigint                                  not null comment '账户分类',
    industry_type_id          bigint                                  not null comment '行业分类',
    system_tag_id             bigint                                  not null comment '系统标签',
    public_policy             decimal(5, 2) default 0.00              not null comment '对公政策',
    public_after              decimal(5, 2) default 0.00              not null,
    private_policy            decimal(5, 2) default 0.00              not null comment '对私政策',
    private_after             decimal(5, 2)                           null comment '对私后返',
    rebate_type_id            bigint                                  not null comment '返点类型',
    deleted                   int           default 1                 not null,
    create_by                 varchar(64)   default '1'               not null,
    create_time               datetime      default CURRENT_TIMESTAMP not null,
    update_by                 varchar(64)   default '1'               not null,
    update_time               datetime      default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP
)
    comment '返点新增审批详细信息表' collate = utf8mb4_bin;

create table if not exists rebate_type
(
    id               bigint auto_increment
        primary key,
    rebate_type_name varchar(10)                           not null comment '返点类型名',
    deleted          int         default 1                 not null,
    create_by        varchar(64) default '1'               not null,
    create_time      datetime    default CURRENT_TIMESTAMP not null,
    update_by        varchar(64) default '1'               not null,
    update_time      datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '返点类型表' collate = utf8mb4_bin;

create table if not exists rebate_update_approval
(
    id                   bigint auto_increment primary key,
    corporate_id         bigint                                not null comment '公司id',
    effective_time       datetime                              null,
    public_policy        decimal(5, 2)                         null comment '对公政策',
    public_after         decimal(5, 2)                         null comment '对公后返',
    private_policy       decimal(5, 2)                         null comment '对私政策',
    private_after        decimal(5, 2)                         null comment '对私后返',
    approval_code        varchar(64)                           not null comment '审批Code,来源飞书审批',
    applicant_id         varchar(64)                           null comment '申请人',
    approval_status_code varchar(30)                           not null comment '审批状态',
    deleted              int         default 1                 not null,
    create_by            varchar(64) default '1'               not null,
    create_time          datetime    default CURRENT_TIMESTAMP not null,
    update_by            varchar(64)                           null,
    update_time          datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '返点更新申请' collate = utf8mb4_bin;

create table if not exists rebate_update_approval_detail
(
    id                        bigint auto_increment
        primary key,
    rebate_update_approval_id bigint                                not null comment '更新返点审批id',
    rebate_info_id            bigint                                not null comment '更新的返点信息',
    deleted                   int         default 1                 not null,
    create_time               datetime    default CURRENT_TIMESTAMP not null,
    create_by                 varchar(64) default '1'               not null,
    update_time               datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    update_by                 varchar(64) default '1'               not null invisible
);

create table if not exists recipient_agent
(
    id           bigint auto_increment comment 'id'
        primary key,
    recipient_id bigint                                not null comment '收款账户id',
    agent_id     varchar(50)                           not null comment '代理商id',
    deleted      int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by    varchar(64) default '1'               null comment '创建人',
    create_time  datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by    varchar(64) default '1'               null comment '更新人',
    update_time  datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '收款账户代理商关联表';

create table if not exists recipient_info
(
    id                bigint auto_increment
        primary key,
    receipt_name      varchar(30)                           not null comment '收款账户全称',
    account_type_code varchar(20)                           not null comment '账户类型',
    bank_card_num     varchar(40)                           not null comment '银行卡号',
    opening_bank      varchar(50)                           not null comment '开户行',
    opening_bank_num  varchar(40)                           null comment '开户行号',
    inbox             varchar(40)                           null comment '收件邮箱',
    email_password    text                                  null comment '邮箱密码',
    head_id           varchar(64)                           not null comment '负责人',
    corporate_id      bigint                               not null comment '关联公司',
    deleted           int         default 1                 not null,
    create_by         varchar(64) default '1'               not null,
    create_time       datetime    default CURRENT_TIMESTAMP not null,
    update_by         varchar(64) default '1'               not null,
    update_time       datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '收款信息表' collate = utf8mb4_bin;


create table if not exists sys_dept
(
    id             varchar(32)                           null,
    open_dept_id   varchar(64)                           null comment '第三方部门id',
    dept_name      varchar(40)                           not null comment '部门名称',
    parent_dept_id varchar(32) default '0'               not null,
    leader_user_id varchar(64)                           null comment '负责人',
    corporate_id   bigint                                not null comment '关联公司',
    order_num      int   default  1                     not null comment '排序',
    deleted        int         default 1                 not null,
    create_by      varchar(64) default '1'               not null,
    create_time    datetime    default CURRENT_TIMESTAMP not null,
    update_by      varchar(64) default '1'               not null,
    update_time    datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    unique key uk_sys_dept_corporate_open (corporate_id, open_dept_id)
)
    comment '部门表' collate = utf8mb4_bin;

create table if not exists sys_dict_item
(
    dict_item_id    bigint auto_increment comment '字典项ID'
        primary key,
    dict_type_code  varchar(30)                           null comment '字典类型代码',
    dict_item_name  varchar(20)                           null comment '字典项名称',
    dict_item_value varchar(30)                           null comment '字典项值',
    sort            int                                   null comment '排序',
    remark          varchar(20)                           null comment '备注',
    deleted         int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by       varchar(64) default '1'               null comment '创建人',
    create_time     datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by       varchar(64) default '1'               null comment '更新人',
    update_time     datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '字典数据表' charset = utf8mb4;

create table if not exists sys_dict_type
(
    dict_type_id   bigint auto_increment comment '字典类型ID'
        primary key,
    dict_type_name varchar(20)                           null comment '字典类型名称',
    dict_type_code varchar(30)                           null comment '字典类型代码',
    remark         varchar(20)                           null comment '备注',
    deleted        int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by      varchar(64) default '1'               null comment '创建人',
    create_time    datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by      varchar(64) default '1'               null comment '更新人',
    update_time    datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '数据字典类型表' charset = utf8mb4;

create table if not exists sys_menu
(
    menu_id        bigint auto_increment comment '菜单ID'
        primary key,
    menu_name      varchar(50)             not null comment '菜单名称',
    parent_id      bigint       default 0  null comment '父菜单ID',
    order_num      int          default 0  null comment '显示顺序',
    path           varchar(200) default '' null comment '路由地址',
    path_key       varchar(255)            null comment '地址key',
    menu_type      char         default '' null comment '菜单类型（M目录 C菜单 F功能）',
    remark         varchar(500) default '' null comment '备注',
    perms          varchar(100)            null comment '权限标识',
    data_selection varchar(10)             null comment '数据权限筛选标识 respons, createby ,all',
    deleted        int          default 1  null comment '删除标志（1代表存在 0代表删除）',
    create_by      varchar(64)  default '' null comment '创建者',
    create_time    datetime                null comment '创建时间',
    update_by      varchar(64)  default '' null comment '更新者',
    update_time    datetime                null comment '更新时间'
)
    comment '菜单权限表';

create table if not exists sys_role
(
    role_id     bigint auto_increment comment '角色ID'
        primary key,
    role_name    varchar(30)                           not null comment '角色名称',
    role_key     varchar(100)                          null comment '角色权限字符串',
    corporate_id bigint                                null comment '公司id',
    role_sort    int                                   null comment '显示顺序',
    deleted      int         default 1                 null comment '删除标志（1代表存在 0代表删除）',
    create_by    varchar(64) default ''                null comment '创建者',
    create_time  datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by    varchar(64) default ''                null comment '更新者',
    update_time  datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    remark       varchar(500)                          null comment '备注'
)
    comment '角色信息表';

create table if not exists sys_role_dept
(
    id          bigint auto_increment comment 'id'
        primary key,
    role_id     bigint                                not null comment '角色ID',
    dept_id     varchar(50)                           not null comment '部门ID',
    deleted     int         default 1                 null comment '删除标志（1代表存在 0代表删除）',
    create_by   varchar(64) default ''                null comment '创建者',
    create_time datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by   varchar(64) default ''                null comment '更新者',
    update_time datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '角色和部门关联表';

create table if not exists sys_role_menu
(
    role_id     bigint                                not null comment '角色ID',
    menu_id     bigint                                not null comment '菜单ID',
    data_scope  int         default 0                 null comment '数据范围（0 无权限 1：查看本人创建 2：查看本人及下级创建 3：查看全部人员创建）',
    deleted     int         default 1                 null comment '删除标志（1代表存在 0代表删除）',
    create_by   varchar(64) default ''                null comment '创建者',
    create_time datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by   varchar(64) default ''                null comment '更新者',
    update_time datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '角色和菜单关联表';

create table if not exists sys_role_menu_data_scope
(
    role_id     bigint                                not null comment '角色ID',
    menu_id     bigint                                not null comment '菜单ID',
    data_scope  int         default 0                 null comment '数据范围（0.无权限  1：查看本人创建 2：查看本人及下级创建 3：查看全部人员创建）',
    deleted     int         default 1                 null comment '删除标志（1代表存在 0代表删除）',
    create_by   varchar(64) default ''                null comment '创建者',
    create_time datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by   varchar(64) default ''                null comment '更新者',
    update_time datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    primary key (role_id, menu_id)
)
    comment '角色和菜单关联表';

create table if not exists sys_user
(
    id           varchar(64)                           not null,
    open_user_id varchar(64)                           null comment '第三方用户id',
    user_name    varchar(60)                           not null comment '用户名',
    email        varchar(100)                          null,
    mobile       varchar(20)                           null,
    gender       varchar(30) default 'CONFIDENTIALITY' not null,
    avatar       text                                  null,
    corporate_id bigint                                not null,
    dept_id      varchar(32)                           null comment '部门id',
    status       varchar(30) default 'EMPLOYED'        not null comment '用户状态',
    version      int         default 0                 not null,
    deleted      int         default 1                 not null,
    create_by    varchar(64) default '1'               not null,
    create_time  datetime    default CURRENT_TIMESTAMP not null,
    update_by    varchar(64) default '1'               not null,
    update_time  datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    unique key uk_sys_user_corporate_open (corporate_id, open_user_id)
)
    comment '用户表' collate = utf8mb4_bin;

create table if not exists sys_user_role
(
    id          bigint auto_increment comment 'id'
        primary key,
    user_id     varchar(50)                           not null comment '用户ID',
    role_id     bigint                                not null comment '角色ID',
    deleted     int         default 1                 null comment '删除标志（1代表存在 0代表删除）',
    create_by   varchar(64) default ''                null comment '创建者',
    create_time datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by   varchar(64) default ''                null comment '更新者',
    update_time datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '用户和角色关联表';

create table if not exists system_tag_info
(
    id              bigint auto_increment comment 'id'
        primary key,
    agent_id        bigint                                null comment '代理商',
    system_tag_name varchar(50)                           null comment '系统标签名称',
    deleted         int         default 1                 not null comment '记录状态 0 不可用，1 可用',
    create_by       varchar(50) default '1'               null comment '创建人',
    create_time     datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by       varchar(50) default '1'               null comment '更新人',
    update_time     datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '系统标签表' charset = utf8mb4;

create table if not exists trans_record
(
    id                  varchar(40)                           not null
        primary key,
    cust_id             varchar(50)                           null comment '所属客户',
    agent_id            bigint                                null comment '代理商',
    acct_id             varchar(20)                           null comment '账户id',
    trans_no            varchar(40)                           null comment '交易编号',
    tran_voucher        varchar(200)                          null comment '交易凭证',
    tran_capital_type   varchar(20)                           null comment '转账资金类型,CREDIT_BIDDING 授信竞价 CREDIT_BRAND 授信品牌 CREDIT_GENERAL 授信通用 PREPAY_BIDDING 预付竞价 PREPAY_BRAND 预付品牌 PREPAY_GENERAL 预付通用',
    acct_type_name      varchar(50)                           null comment '账户分类名称',
    acct_type_id        bigint                                null comment '账户分类id',
    amount              decimal(14, 2)                        null comment '交易金额',
    rebate_policy       decimal(14, 2)                        null comment '返点政策',
    rebate_type_name    varchar(10)                           null comment '返点类型名称',
    rebate_amount       decimal(14, 2)                        null comment '返点后金额',
    customer_reserve_id varchar(32)                           null comment '备款账户id',
    tran_in_adv_id      bigint                                null comment '转入账户id',
    tran_in_adv_name    varchar(50)                           null comment '转入账户名称',
    tran_out_adv_id     bigint                                null comment '转出账户id',
    tran_out_adv_name   varchar(50)                           null comment '转出账户名称',
    tran_type           int         default 0                 not null comment '交易类型 1 充值，2 退款 3 退款',
    tran_time           datetime                              null comment '交易时间',
    tran_status         int                                   not null comment '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
    reason              varchar(100)                          null comment '失败原因',
    deleted             int         default 1                 not null,
    create_by           varchar(64) default '1'               null,
    create_time         datetime    default CURRENT_TIMESTAMP not null,
    update_by           varchar(64) default '1'               not null,
    update_time         datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '交易记录表' collate = utf8mb4_bin;

create table if not exists trans_record_detail
(
    id                    bigint auto_increment
        primary key,
    cust_id               varchar(50)                           null comment '所属客户',
    advertiser_id         bigint                                null comment '广告账户id',
    advertiser_name       varchar(50)                           null comment '广告账户名称',
    system_tag_name       varchar(50)                           null comment '系统标签',
    system_tag_id         bigint                                null comment '系统标签',
    acct_type_name        varchar(50)                           null comment '账户分类名称',
    acct_type_id          bigint                                null comment '账户分类id',
    customer_reserve_name varchar(50)                           null comment '备款账户',
    customer_reserve_id   varchar(32)                           null comment '备款账户id',
    industry_class_name   varchar(50)                           null comment '行业分类',
    industry_class_id     bigint                                null comment '账户分类id',
    agent_name            varchar(100)                          null comment '代理商',
    agent_id              bigint                                null comment '代理商',
    platform_name         varchar(50)                           null comment '营销平台',
    amount                decimal(14, 2)                        not null comment '交易金额',
    rebate_amount         decimal(14, 2)                        null comment '返点后金额',
    rebate_policy         decimal(14, 2)                        null comment '返点政策',
    rebate_type_name      varchar(10)                           null comment '返点类型名称',
    trans_no              varchar(32)                           null comment '交易编号',
    tran_out_id           varchar(32)                           null comment '关联充值id',
    tran_id               varchar(40)                           null comment '交易id',
    tran_time             datetime                              null comment '交易时间',
    tran_type             int         default 0                 not null comment '交易类型 1 充值，2 退款 3 退款',
    deleted               int         default 1                 not null,
    create_by             varchar(64) default '1'               not null,
    create_time           datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_by             varchar(64) default '1'               not null,
    update_time           datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '交易记录表' collate = utf8mb4_bin;


create table if not exists feishu_message_card_info
(
    id                          bigint auto_increment
        primary key,
    corporate_id                bigint                                not null comment '公司id',
    feishu_message_card_type_id bigint                                not null comment '飞书消息卡片类型id',
    template_id                 varchar(32)                           not null comment '飞书消息模版id',
    deleted                     int         default 1                 not null,
    create_by                   varchar(64) default '1'               null,
    create_time                 datetime    default CURRENT_TIMESTAMP not null,
    update_by                   varchar(64) default '1'               not null,
    update_time                 datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '飞速消息卡片信息';

create table if not exists feishu_message_card_type
(
    id          bigint auto_increment
        primary key,
    type_name   varchar(30)                           null comment '类型名称',
    deleted     int         default 1                 not null,
    create_by   varchar(64) default '1'               not null,
    create_time datetime    default CURRENT_TIMESTAMP not null,
    update_by   varchar(64) default '1'               not null,
    update_time datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '飞书消息卡片类型';




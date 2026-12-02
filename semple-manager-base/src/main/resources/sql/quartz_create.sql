create table if not exists sys_job
(
    id              bigint auto_increment
        primary key,
    job_id          varchar(64)                        not null,
    job_name        varchar(50)                        not null comment '任务名称',
    job_group       varchar(50)                        not null comment '任务组',
    job_class       varchar(100)                       not null comment '任务类',
    data            text                               null comment '传参数据',
    start_time      datetime                           null comment '开始时间',
    cron_expression varchar(50)                        null,
    is_immediate    int      default 0                 not null comment '是否立即执行(0 否 1是)',
    second          int                                null comment '间隔时间秒',
    minute          int                                null comment '间隔时间分钟',
    hour            int                                null comment '间隔时间小时',
    status          int      default 0                 not null comment '0 未启动 1.待执行 2 执行中 3 执行结束',
    create_time     datetime default CURRENT_TIMESTAMP not null,
    update_time     datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment '任务表';

create table if not exists sys_job_log
(
    id             bigint auto_increment
        primary key,
    sys_job_id     bigint                             not null,
    job_name       varchar(100)                       null,
    job_group      varchar(30)                        null,
    next_fire_time datetime                           null,
    remark         text                               null comment '备注',
    status         int                                null comment '1 成功 0 失败',
    create_tiem    datetime default CURRENT_TIMESTAMP not null
)
    comment '系统日志' collate = utf8mb4_bin;


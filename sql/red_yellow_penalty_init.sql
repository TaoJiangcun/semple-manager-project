-- 红黄扣罚一期：消息类型及菜单权限初始化（在目标业务库执行）。
-- 先执行 red_yellow_penalty.sql 建表，再执行本脚本；支持重复执行。
-- 可先设置 @red_yellow_operator_id 为执行人的系统用户 ID，用于审计。
-- 菜单父级沿用原“账户扣罚”菜单的父级，不依赖各环境中的固定菜单 ID。
-- 本脚本创建可配置的权限节点，具体角色授权及群聊绑定通过现有管理界面完成。
SET @red_yellow_operator_id = COALESCE(@red_yellow_operator_id, '');

START TRANSACTION;

INSERT INTO message_type (message_type_name, deleted, create_by, create_time, update_by, update_time)
SELECT '红黄牌扣罚审批提醒', 1, @red_yellow_operator_id, NOW(), @red_yellow_operator_id, NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM message_type
    WHERE message_type_name = '红黄牌扣罚审批提醒' AND deleted = 1
);

SET @red_yellow_parent_id = (
    SELECT parent_id FROM sys_menu
    WHERE perms = 'accountPenalty:find:page' AND deleted = 1
    ORDER BY menu_id LIMIT 1
);

INSERT INTO sys_menu (
    menu_name, parent_id, order_num, path, path_key, menu_type, remark,
    perms, data_selection, deleted, create_by, create_time, update_by, update_time
)
SELECT '红黄扣罚', @red_yellow_parent_id, 99, '/layout/redYellowPenalty', 'redYellowPenalty', 'C',
       '红黄牌扣罚列表；数据范围按客户负责人配置', 'redYellowPenalty:find:page', 'respons', 1,
       @red_yellow_operator_id, NOW(), @red_yellow_operator_id, NOW()
WHERE @red_yellow_parent_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'redYellowPenalty:find:page' AND deleted = 1);

-- 对已手工创建但尚未启用数据范围选择的菜单补齐配置。
UPDATE sys_menu SET data_selection = 'respons', update_by = @red_yellow_operator_id, update_time = NOW()
WHERE perms = 'redYellowPenalty:find:page' AND deleted = 1
  AND (data_selection IS NULL OR data_selection = '');

SET @red_yellow_menu_id = (
    SELECT menu_id FROM sys_menu
    WHERE perms = 'redYellowPenalty:find:page' AND deleted = 1
    ORDER BY menu_id LIMIT 1
);

INSERT INTO sys_menu (
    menu_name, parent_id, order_num, path, path_key, menu_type, remark,
    perms, data_selection, deleted, create_by, create_time, update_by, update_time
)
SELECT seed.menu_name, @red_yellow_menu_id, seed.order_num, '', seed.path_key, 'F', '',
       seed.perms, '', 1, @red_yellow_operator_id, NOW(), @red_yellow_operator_id, NOW()
FROM (
    SELECT '添加记录' AS menu_name, 1 AS order_num, 'redYellowPenaltyAdd' AS path_key,
           'redYellowPenalty:add' AS perms
    UNION ALL
    SELECT '导出', 2, 'redYellowPenaltyExport', 'redYellowPenalty:export'
    UNION ALL
    SELECT '审批', 3, 'redYellowPenaltyApproval', 'redYellowPenalty:updateApprovalStatus'
) seed
WHERE @red_yellow_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.perms = seed.perms AND existing.deleted = 1);

COMMIT;

-- 上线检查：应返回 1 条消息类型和 4 条菜单／功能节点。
SELECT id, message_type_name FROM message_type
WHERE message_type_name = '红黄牌扣罚审批提醒' AND deleted = 1;
SELECT menu_id, menu_name, parent_id, perms, data_selection FROM sys_menu
WHERE perms IN ('redYellowPenalty:find:page', 'redYellowPenalty:add',
                'redYellowPenalty:export', 'redYellowPenalty:updateApprovalStatus') AND deleted = 1;
SELECT CASE WHEN @red_yellow_menu_id IS NULL
    THEN '菜单未初始化：请先确认原账户扣罚菜单 accountPenalty:find:page 已配置'
    ELSE '节点初始化完成：请配置角色功能权限、列表数据范围及消息推送群'
END AS configuration_status;

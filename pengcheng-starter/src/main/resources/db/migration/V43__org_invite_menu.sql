-- ========================================================
-- V43__org_invite_menu.sql
-- 组织邀请菜单：企业注册后的成员邀请后台入口
-- ========================================================

INSERT INTO sys_menu (parent_id, name, type, path, component, permission, icon, sort, visible, status, is_frame, deleted)
SELECT p.id, '成员邀请', 2, '/org/invite', 'org/invite/index', 'sys:dept:list', 'MailOutline', 3, 1, 1, 0, 0
FROM sys_menu p
WHERE p.name = '组织管理' AND p.parent_id = 0 AND p.deleted = 0
  AND NOT EXISTS (
    SELECT 1 FROM sys_menu
    WHERE name = '成员邀请' AND parent_id = p.id AND deleted = 0
  );

UPDATE sys_menu m
JOIN sys_menu p ON p.name = '组织管理' AND p.parent_id = 0 AND p.deleted = 0
SET m.sort = 1
WHERE m.name = '部门管理' AND m.parent_id = p.id AND m.deleted = 0;

UPDATE sys_menu m
JOIN sys_menu p ON p.name = '组织管理' AND p.parent_id = 0 AND p.deleted = 0
SET m.sort = 2
WHERE m.name = '岗位管理' AND m.parent_id = p.id AND m.deleted = 0;

UPDATE sys_menu m
JOIN sys_menu p ON p.name = '组织管理' AND p.parent_id = 0 AND p.deleted = 0
SET m.sort = 3
WHERE m.name = '成员邀请' AND m.parent_id = p.id AND m.deleted = 0;

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, invite.id
FROM sys_role_menu rm
JOIN sys_menu org_dir ON org_dir.name = '组织管理' AND org_dir.parent_id = 0 AND org_dir.deleted = 0
JOIN sys_menu dept_menu ON dept_menu.name = '部门管理' AND dept_menu.parent_id = org_dir.id AND dept_menu.deleted = 0
JOIN sys_menu invite ON invite.name = '成员邀请' AND invite.parent_id = org_dir.id AND invite.deleted = 0
WHERE rm.menu_id IN (org_dir.id, dept_menu.id)
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu existing
    WHERE existing.role_id = rm.role_id AND existing.menu_id = invite.id
  );

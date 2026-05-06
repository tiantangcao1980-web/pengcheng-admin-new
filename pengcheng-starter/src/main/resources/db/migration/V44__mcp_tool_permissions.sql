-- MCP 工具操作权限
-- 说明：MCP 工具页面已有 ai:mcp:list 菜单权限；执行和启禁用属于更高风险操作，拆成独立按钮权限。

INSERT INTO sys_menu (parent_id, name, type, path, component, permission, icon, sort, visible, status, is_frame, deleted)
SELECT p.id, 'MCP工具执行', 3, '', NULL, 'ai:mcp:execute', NULL, 1, 1, 1, 0, 0
FROM sys_menu p
WHERE p.name = 'MCP 工具' AND p.deleted = 0
AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission = 'ai:mcp:execute' AND deleted = 0);

INSERT INTO sys_menu (parent_id, name, type, path, component, permission, icon, sort, visible, status, is_frame, deleted)
SELECT p.id, 'MCP工具管理', 3, '', NULL, 'ai:mcp:manage', NULL, 2, 1, 1, 0, 0
FROM sys_menu p
WHERE p.name = 'MCP 工具' AND p.deleted = 0
AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission = 'ai:mcp:manage' AND deleted = 0);

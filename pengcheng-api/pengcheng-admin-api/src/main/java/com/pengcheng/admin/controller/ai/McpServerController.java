package com.pengcheng.admin.controller.ai;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.pengcheng.ai.audit.service.AiToolAuditService;
import com.pengcheng.ai.config.AiProperties;
import com.pengcheng.ai.mcp.McpToolRegistry;
import com.pengcheng.ai.mcp.McpToolResult;
import com.pengcheng.ai.orchestration.AgentIntent;
import com.pengcheng.ai.orchestration.AgentScene;
import com.pengcheng.common.result.Result;
import com.pengcheng.system.annotation.Log;
import com.pengcheng.system.annotation.Log.BusinessType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * MCP Server 端点。
 *
 * <p>权限说明：
 * <ul>
 *   <li>{@code ai:mcp:list}：列出工具描述（含 inputSchema）</li>
 *   <li>{@code ai:mcp:execute}：执行 Tool；同时需在 {@code pengcheng.ai.mcp.allowed-tools} 白名单中</li>
 *   <li>{@code ai:mcp:manage}：启用/禁用 Tool（修改运行时状态属敏感操作）</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
public class McpServerController {

    private final McpToolRegistry toolRegistry;
    private final AiProperties aiProperties;
    private final AiToolAuditService auditService;

    /** 列出所有已注册的 MCP Tool（含 Schema） */
    @GetMapping("/tools")
    @SaCheckPermission("ai:mcp:list")
    @Log(title = "MCP工具列表", businessType = BusinessType.QUERY, isSaveResponseData = false)
    public Result<List<Map<String, Object>>> listTools() {
        return Result.ok(toolRegistry.getToolDescriptors());
    }

    /** 执行 MCP Tool */
    @PostMapping("/tools/{name}/execute")
    @SaCheckPermission("ai:mcp:execute")
    @Log(title = "MCP工具执行", businessType = BusinessType.OTHER,
            isSaveRequestData = false, isSaveResponseData = false)
    public Result<McpToolResult> executeTool(@PathVariable String name,
                                             @RequestBody(required = false) Map<String, Object> arguments) {
        if (!isToolAllowed(name)) {
            log.warn("[MCP] 拒绝执行非白名单工具: name={} userId={}", name, currentUserIdQuiet());
            return Result.fail("工具未在白名单中: " + name);
        }

        long started = System.nanoTime();
        Long userId = currentUserIdQuiet();
        List<String> roleCodes = currentRoleCodesQuiet();
        AgentIntent intent = resolveIntent(name);
        Map<String, Object> safeArguments = arguments == null ? Collections.emptyMap() : arguments;
        String requestSummary = summarizeArguments(name, safeArguments);
        try {
            McpToolResult result = toolRegistry.executeTool(name, safeArguments);
            long latencyMs = elapsedMs(started);
            if (result.isError()) {
                String errorMessage = firstText(result);
                auditService.recordFailure(name, AgentScene.ADMIN, intent, null, userId, roleCodes,
                        requestSummary, latencyMs, "MCP", new IllegalStateException(errorMessage));
                return Result.fail(errorMessage);
            }
            auditService.recordSuccess(name, AgentScene.ADMIN, intent, null, userId, roleCodes,
                    requestSummary, summarizeResult(result), latencyMs, "MCP");
            return Result.ok(result);
        } catch (Exception e) {
            auditService.recordFailure(name, AgentScene.ADMIN, intent, null, userId, roleCodes,
                    requestSummary, elapsedMs(started), "MCP", e);
            log.error("[MCP] 执行 Tool 异常: name={}", name, e);
            return Result.fail("工具执行异常: " + e.getMessage());
        }
    }

    /** 启用 MCP Tool */
    @PostMapping("/tools/{name}/enable")
    @SaCheckPermission("ai:mcp:manage")
    @Log(title = "MCP工具启用", businessType = BusinessType.UPDATE)
    public Result<Void> enableTool(@PathVariable String name) {
        long started = System.nanoTime();
        toolRegistry.enable(name);
        recordManagementAudit(name, "enable", started);
        return Result.ok();
    }

    /** 禁用 MCP Tool */
    @PostMapping("/tools/{name}/disable")
    @SaCheckPermission("ai:mcp:manage")
    @Log(title = "MCP工具禁用", businessType = BusinessType.UPDATE)
    public Result<Void> disableTool(@PathVariable String name) {
        long started = System.nanoTime();
        toolRegistry.disable(name);
        recordManagementAudit(name, "disable", started);
        return Result.ok();
    }

    private boolean isToolAllowed(String name) {
        AiProperties.Mcp mcp = aiProperties == null ? null : aiProperties.getMcp();
        return mcp != null
                && (mcp.isAllowAll() || (mcp.getAllowedTools() != null && mcp.getAllowedTools().contains(name)));
    }

    private void recordManagementAudit(String name, String action, long started) {
        auditService.recordSuccess(name, AgentScene.ADMIN, resolveIntent(name), null,
                currentUserIdQuiet(), currentRoleCodesQuiet(), "tool=" + name + ",action=" + action,
                "updated", elapsedMs(started), "MCP");
    }

    private AgentIntent resolveIntent(String toolName) {
        if ("customer_query".equals(toolName)) {
            return AgentIntent.CUSTOMER;
        }
        if ("report_query".equals(toolName)) {
            return AgentIntent.REPORT;
        }
        return AgentIntent.GENERAL;
    }

    private Long currentUserIdQuiet() {
        try {
            return StpUtil.getLoginIdAsLong();
        } catch (Exception ex) {
            return null;
        }
    }

    private List<String> currentRoleCodesQuiet() {
        try {
            return StpUtil.getRoleList();
        } catch (Exception ex) {
            return List.of();
        }
    }

    private String summarizeArguments(String toolName, Map<String, Object> arguments) {
        return "tool=" + toolName + ",keys=" + arguments.keySet().stream().sorted().toList();
    }

    private String summarizeResult(McpToolResult result) {
        String firstText = firstText(result);
        if ("工具执行失败".equals(firstText)) {
            int contentCount = result.content() == null ? 0 : result.content().size();
            return "isError=" + result.isError() + ",contentCount=" + contentCount;
        }
        return firstText.length() > 400 ? firstText.substring(0, 400) : firstText;
    }

    private String firstText(McpToolResult result) {
        if (result.content() == null || result.content().isEmpty()) {
            return "工具执行失败";
        }
        Object text = result.content().get(0).get("text");
        return text != null ? text.toString() : "工具执行失败";
    }

    private long elapsedMs(long started) {
        return (System.nanoTime() - started) / 1_000_000;
    }
}

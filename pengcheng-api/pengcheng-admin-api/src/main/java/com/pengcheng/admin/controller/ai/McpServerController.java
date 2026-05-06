package com.pengcheng.admin.controller.ai;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.pengcheng.ai.audit.service.AiToolAuditService;
import com.pengcheng.ai.mcp.McpToolRegistry;
import com.pengcheng.ai.mcp.McpToolResult;
import com.pengcheng.ai.orchestration.AgentIntent;
import com.pengcheng.ai.orchestration.AgentScene;
import com.pengcheng.common.result.Result;
import com.pengcheng.system.annotation.Log;
import com.pengcheng.system.annotation.Log.BusinessType;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * MCP Server 端点
 * 提供 MCP 协议兼容的 Tool 查询和执行接口
 */
@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
public class McpServerController {

    private final McpToolRegistry toolRegistry;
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
                                              @RequestBody Map<String, Object> arguments) {
        long started = System.nanoTime();
        Long userId = StpUtil.getLoginIdAsLong();
        List<String> roleCodes = StpUtil.getRoleList();
        AgentIntent intent = resolveIntent(name);
        String requestSummary = summarizeArguments(arguments);
        try {
            McpToolResult result = toolRegistry.executeTool(name, arguments);
            long latencyMs = elapsedMs(started);
            if (result.isError()) {
                String errorMessage = firstText(result);
                auditService.recordFailure(name, AgentScene.ADMIN, intent, null, userId, roleCodes,
                        requestSummary, latencyMs, "mcp.admin.execute", new IllegalStateException(errorMessage));
                return Result.fail(errorMessage);
            }
            auditService.recordSuccess(name, AgentScene.ADMIN, intent, null, userId, roleCodes,
                    requestSummary, summarizeResult(result), latencyMs, "mcp.admin.execute");
            return Result.ok(result);
        } catch (RuntimeException e) {
            auditService.recordFailure(name, AgentScene.ADMIN, intent, null, userId, roleCodes,
                    requestSummary, elapsedMs(started), "mcp.admin.execute", e);
            throw e;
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

    private void recordManagementAudit(String name, String action, long started) {
        auditService.recordSuccess(name, AgentScene.ADMIN, resolveIntent(name), null,
                StpUtil.getLoginIdAsLong(), StpUtil.getRoleList(), "action=" + action,
                "updated", elapsedMs(started), "mcp.admin." + action);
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

    private String summarizeArguments(Map<String, Object> arguments) {
        if (arguments == null || arguments.isEmpty()) {
            return "keys=[]";
        }
        return "keys=" + arguments.keySet().stream().sorted().toList();
    }

    private String summarizeResult(McpToolResult result) {
        int contentCount = result.content() == null ? 0 : result.content().size();
        return "isError=" + result.isError() + ",contentCount=" + contentCount;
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

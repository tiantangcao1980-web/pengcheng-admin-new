package com.pengcheng.admin.controller.ai;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.pengcheng.system.annotation.Log;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class McpServerControllerSecurityTest {

    @Test
    void mcpEndpointsDeclareOperationPermissions() throws NoSuchMethodException {
        assertPermission(McpServerController.class.getMethod("listTools"), "ai:mcp:list");
        assertPermission(McpServerController.class.getMethod("executeTool", String.class, Map.class), "ai:mcp:execute");
        assertPermission(McpServerController.class.getMethod("enableTool", String.class), "ai:mcp:manage");
        assertPermission(McpServerController.class.getMethod("disableTool", String.class), "ai:mcp:manage");
    }

    @Test
    void executeEndpointDoesNotPersistRawToolPayloadsInOperationLog() throws NoSuchMethodException {
        Method execute = McpServerController.class.getMethod("executeTool", String.class, Map.class);
        Log log = execute.getAnnotation(Log.class);

        assertThat(log).isNotNull();
        assertThat(log.isSaveRequestData()).isFalse();
        assertThat(log.isSaveResponseData()).isFalse();
    }

    @Test
    void noEndpointShouldBePubliclyAccessible() {
        for (String methodName : new String[] {"listTools", "executeTool", "enableTool", "disableTool"}) {
            boolean hasGuard = java.util.Arrays.stream(McpServerController.class.getDeclaredMethods())
                    .filter(method -> method.getName().equals(methodName))
                    .allMatch(method -> method.isAnnotationPresent(SaCheckPermission.class));
            assertThat(hasGuard)
                    .as("端点 %s 必须有 @SaCheckPermission", methodName)
                    .isTrue();
        }
    }

    private void assertPermission(Method method, String expected) {
        SaCheckPermission permission = method.getAnnotation(SaCheckPermission.class);

        assertThat(permission).isNotNull();
        assertThat(permission.value()).containsExactly(expected);
    }
}

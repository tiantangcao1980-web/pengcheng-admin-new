package com.pengcheng.ai.mcp;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class McpToolRegistryTest {

    @Test
    void constructorRegistersOnlyAllowedTools() {
        McpToolRegistry registry = new McpToolRegistry(List.of(
                new TestTool("customer_query"),
                new TestTool("unsafe_shell")
        ));

        assertThat(registry.findTool("customer_query")).isPresent();
        assertThat(registry.findTool("unsafe_shell")).isEmpty();
        assertThat(registry.getToolDescriptors())
                .extracting(desc -> desc.get("name"))
                .containsExactly("customer_query");
    }

    @Test
    void disabledToolCannotExecuteAndCanBeReenabled() {
        McpToolRegistry registry = new McpToolRegistry(List.of(new TestTool("report_query")));

        registry.disable("report_query");
        assertThat(registry.isEnabled("report_query")).isFalse();
        assertThat(registry.executeTool("report_query", Map.of()).isError()).isTrue();

        registry.enable("report_query");
        McpToolResult result = registry.executeTool("report_query", Map.of());

        assertThat(registry.isEnabled("report_query")).isTrue();
        assertThat(result.isError()).isFalse();
        assertThat(result.content().get(0).get("text")).isEqualTo("ok");
    }

    @Test
    void enableOrDisableUnknownToolIsRejected() {
        McpToolRegistry registry = new McpToolRegistry(List.of(new TestTool("commission_calculate")));

        assertThatThrownBy(() -> registry.enable("missing_tool"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("未找到工具");
        assertThatThrownBy(() -> registry.disable("missing_tool"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("未找到工具");
    }

    private record TestTool(String name) implements McpTool {
        @Override
        public String description() {
            return name + " description";
        }

        @Override
        public Map<String, Object> inputSchema() {
            return Map.of("type", "object");
        }

        @Override
        public McpToolResult execute(Map<String, Object> arguments) {
            return McpToolResult.text("ok");
        }
    }
}

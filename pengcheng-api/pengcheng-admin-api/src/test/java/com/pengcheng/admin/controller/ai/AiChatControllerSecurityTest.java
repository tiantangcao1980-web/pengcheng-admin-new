package com.pengcheng.admin.controller.ai;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.pengcheng.ai.orchestration.AgentOrchestratorService;
import com.pengcheng.ai.orchestration.AgentScene;
import com.pengcheng.ai.orchestration.OrchestratedChatResult;
import com.pengcheng.common.result.Result;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AiChatControllerSecurityTest {

    private final StubAgentOrchestratorService agentOrchestratorService = new StubAgentOrchestratorService();
    private final AiChatController controller = new AiChatController(agentOrchestratorService);

    @Test
    void chatEndpointsRequireAiChatPermission() throws NoSuchMethodException {
        assertPermission(AiChatController.class.getMethod("chat", AiChatController.ChatRequest.class));
        assertPermission(AiChatController.class.getMethod("streamChat", AiChatController.ChatRequest.class));
    }

    @Test
    void chatResponseKeepsContentAndReplyAliasesForCopilotClients() {
        agentOrchestratorService.nextResult = new OrchestratedChatResult(
                "建议优先跟进高意向客户",
                "text",
                "conv-out",
                "customer-agent",
                Map.of("priority", "high")
        );

        Result<AiChatController.ChatResponse> result = controller.chat(
                new AiChatController.ChatRequest("查询客户跟进建议", "conv-in", 8L)
        );

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData().content()).isEqualTo("建议优先跟进高意向客户");
        assertThat(result.getData().reply()).isEqualTo("建议优先跟进高意向客户");
        assertThat(result.getData().conversationId()).isEqualTo("conv-out");
        assertThat(result.getData().routedAgent()).isEqualTo("customer-agent");
        assertThat(result.getData().structuredData()).containsEntry("priority", "high");
        assertThat(agentOrchestratorService.lastConversationId).isEqualTo("conv-in");
        assertThat(agentOrchestratorService.lastMessage).isEqualTo("查询客户跟进建议");
        assertThat(agentOrchestratorService.lastScene).isEqualTo(AgentScene.ADMIN);
        assertThat(agentOrchestratorService.lastProjectId).isEqualTo(8L);
    }

    private void assertPermission(Method method) {
        SaCheckPermission permission = method.getAnnotation(SaCheckPermission.class);

        assertThat(permission).isNotNull();
        assertThat(permission.value()).containsExactly("ai:chat:list");
    }

    private static final class StubAgentOrchestratorService extends AgentOrchestratorService {

        private OrchestratedChatResult nextResult;
        private String lastConversationId;
        private String lastMessage;
        private AgentScene lastScene;
        private Long lastProjectId;

        private StubAgentOrchestratorService() {
            super(null, null, null, null, null, null, List.of(), null, null);
        }

        @Override
        public OrchestratedChatResult orchestrate(String conversationId,
                                                  String message,
                                                  AgentScene scene,
                                                  Long projectIdHint) {
            lastConversationId = conversationId;
            lastMessage = message;
            lastScene = scene;
            lastProjectId = projectIdHint;
            return nextResult;
        }
    }
}

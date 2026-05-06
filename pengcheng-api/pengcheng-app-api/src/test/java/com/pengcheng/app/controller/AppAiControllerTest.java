package com.pengcheng.app.controller;

import com.pengcheng.ai.config.AiProperties;
import com.pengcheng.ai.orchestration.AgentOrchestratorService;
import com.pengcheng.ai.orchestration.AgentScene;
import com.pengcheng.ai.orchestration.OrchestratedChatResult;
import com.pengcheng.app.dto.AiChatVO;
import com.pengcheng.app.dto.AppChatDTO;
import com.pengcheng.common.result.Result;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

import static org.assertj.core.api.Assertions.assertThat;

class AppAiControllerTest {

    private final StubAgentOrchestratorService agentOrchestratorService = new StubAgentOrchestratorService();
    private final AiProperties aiProperties = new AiProperties();
    private final Executor directExecutor = Runnable::run;

    private final AppAiController controller = new AppAiController(
            agentOrchestratorService,
            null,
            null,
            directExecutor,
            aiProperties
    );

    @Test
    void chatResponseKeepsContentAndReplyAliasesForCopilotClients() {
        aiProperties.setChatTimeoutSeconds(3);
        agentOrchestratorService.nextResult = new OrchestratedChatResult(
                "本月业绩排行已生成",
                "table",
                "app-conv-out",
                "report-agent",
                Map.of("rows", 3)
        );

        Result<AiChatVO> result = controller.chat(AppChatDTO.builder()
                .message("本月业绩排行")
                .conversationId("app-conv")
                .projectId(12L)
                .build());

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData().getContent()).isEqualTo("本月业绩排行已生成");
        assertThat(result.getData().getReply()).isEqualTo("本月业绩排行已生成");
        assertThat(result.getData().getDisplayType()).isEqualTo("table");
        assertThat(result.getData().getConversationId()).isEqualTo("app-conv-out");
        assertThat(result.getData().getRoutedAgent()).isEqualTo("report-agent");
        assertThat(result.getData().getStructuredData()).containsEntry("rows", 3);
        assertThat(agentOrchestratorService.lastConversationId).isEqualTo("app-conv");
        assertThat(agentOrchestratorService.lastMessage).isEqualTo("本月业绩排行");
        assertThat(agentOrchestratorService.lastScene).isEqualTo(AgentScene.APP);
        assertThat(agentOrchestratorService.lastProjectId).isEqualTo(12L);
    }

    @Test
    void chatRejectsBlankMessageBeforeOrchestration() {
        Result<AiChatVO> result = controller.chat(AppChatDTO.builder().message(" ").build());

        assertThat(result.getCode()).isEqualTo(400);
        assertThat(result.getMessage()).isEqualTo("消息内容不能为空");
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

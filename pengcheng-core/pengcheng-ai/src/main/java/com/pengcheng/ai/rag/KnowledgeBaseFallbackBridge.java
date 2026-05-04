package com.pengcheng.ai.rag;

import com.pengcheng.ai.service.AiFallbackHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 把 {@link KnowledgeBaseService} 接入 {@link AiFallbackHandler} 的 L2 RAG fallback。
 * <p>
 * 通过桥接器隔离 fallback 模块对 RAG 模块的硬依赖，避免循环 bean。
 * 使用 {@code @Lazy} 防止 bean 加载顺序冲突。
 *
 * @see WP-S6-C-2 Agent 降级链
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeBaseFallbackBridge implements AiFallbackHandler.FallbackRagBridge {

    @Lazy
    private final KnowledgeBaseService knowledgeBaseService;

    @Override
    public String queryRag(String question) {
        try {
            return knowledgeBaseService.queryKnowledge(question, null);
        } catch (Exception ex) {
            log.warn("[FallbackBridge] RAG 查询失败: {}", ex.getMessage());
            return null;
        }
    }
}

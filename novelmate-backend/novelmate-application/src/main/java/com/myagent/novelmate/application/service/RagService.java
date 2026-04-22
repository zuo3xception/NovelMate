package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.knowledge.QAResponse;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle;
import com.myagent.novelmate.infrastructure.repository.KnowledgeArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * RAG (Retrieval-Augmented Generation) 服务
 * 提供基于知识库的AI问答功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RagService {

    private final KnowledgeArticleRepository articleRepository;

    // Spring AI ChatClient (需要配置后注入)
    // private final ChatClient chatClient;

    /**
     * 回答用户问题
     * 1. 从知识库检索相关内容
     * 2. 构建增强提示词
     * 3. 调用LLM生成答案（当前返回模拟响应）
     */
    public QAResponse answerQuestion(String question, String context) {
        // 1. 检索相关知识
        List<Map<String, Object>> searchResults = retrieveKnowledge(question);

        // 2. 构建增强提示词
        String prompt = buildRagPrompt(question, searchResults, context);

        // 3. 调用 LLM 生成答案 (当前返回模拟响应)
        // TODO: 集成 Spring AI ChatClient
        String answer = generateMockAnswer(question, searchResults);

        // 4. 提取来源和计算置信度
        List<Map<String, Object>> sources = extractSources(searchResults);
        double confidence = calculateConfidence(searchResults);

        log.info("RAG question answered with confidence: {}", confidence);
        return new QAResponse(answer, sources, confidence);
    }

    /**
     * 从知识库检索相关内容
     */
    private List<Map<String, Object>> retrieveKnowledge(String query) {
        List<Map<String, Object>> results = new ArrayList<>();

        // 从数据库检索热门文章作为相关知识
        List<KnowledgeArticle> articles = articleRepository
            .findByIsPublicTrueOrderByViewCountDesc(PageRequest.of(0, 5)).getContent();

        for (KnowledgeArticle article : articles) {
            Map<String, Object> result = new HashMap<>();
            result.put("type", "database");
            result.put("content", article.getContent());
            result.put("metadata", Map.of(
                "id", article.getId(),
                "title", article.getTitle(),
                "type", article.getKnowledgeType().name()
            ));
            result.put("score", calculateRelevanceScore(query, article));
            results.add(result);
        }

        // 按相关性排序
        results.sort((a, b) -> Double.compare(
            (Double) b.getOrDefault("score", 0.0),
            (Double) a.getOrDefault("score", 0.0)
        ));

        return results.subList(0, Math.min(3, results.size()));
    }

    /**
     * 计算查询与文章的相关性分数
     */
    private double calculateRelevanceScore(String query, KnowledgeArticle article) {
        String lowerQuery = query.toLowerCase();
        String title = article.getTitle() != null ? article.getTitle().toLowerCase() : "";
        String content = article.getContent() != null ? article.getContent().toLowerCase() : "";
        String summary = article.getSummary() != null ? article.getSummary().toLowerCase() : "";

        double score = 0.0;

        // 标题匹配权重最高
        if (title.contains(lowerQuery)) {
            score += 0.5;
        }

        // 摘要匹配
        if (summary.contains(lowerQuery)) {
            score += 0.3;
        }

        // 内容匹配
        if (content.contains(lowerQuery)) {
            score += 0.2;
        }

        // 关键词匹配
        String[] keywords = lowerQuery.split("\\s+");
        for (String keyword : keywords) {
            if (keyword.length() > 1) {
                if (title.contains(keyword)) score += 0.1;
                if (content.contains(keyword)) score += 0.05;
            }
        }

        return Math.min(1.0, score);
    }

    /**
     * 构建 RAG 提示词
     */
    private String buildRagPrompt(String question, List<Map<String, Object>> knowledge, String context) {
        StringBuilder contextText = new StringBuilder();
        for (int i = 0; i < knowledge.size(); i++) {
            Map<String, Object> k = knowledge.get(i);
            String content = (String) k.get("content");
            contextText.append("[").append(i + 1).append("] ")
                .append(content != null && content.length() > 500
                    ? content.substring(0, 500) + "..."
                    : content)
                .append("\n\n");
        }

        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的写作助手。请根据以下参考知识回答用户的问题。\n\n");
        prompt.append("参考知识:\n").append(contextText).append("\n");

        if (context != null && !context.isEmpty()) {
            prompt.append("额外上下文:").append(context).append("\n");
        }

        prompt.append("用户问题:").append(question).append("\n\n");
        prompt.append("请根据参考知识给出详细、准确的回答。如果参考知识不足以回答问题，请诚实说明。\n\n");
        prompt.append("回答:");

        return prompt.toString();
    }

    /**
     * 提取来源信息
     */
    private List<Map<String, Object>> extractSources(List<Map<String, Object>> knowledge) {
        List<Map<String, Object>> sources = new ArrayList<>();
        for (Map<String, Object> k : knowledge) {
            @SuppressWarnings("unchecked")
            Map<String, Object> metadata = (Map<String, Object>) k.getOrDefault("metadata", Map.of());
            sources.add(Map.of(
                "title", metadata.getOrDefault("title", "Unknown"),
                "type", metadata.getOrDefault("type", "Unknown"),
                "id", metadata.get("id")
            ));
        }
        return sources;
    }

    /**
     * 计算置信度
     */
    private double calculateConfidence(List<Map<String, Object>> knowledge) {
        if (knowledge.isEmpty()) {
            return 0.0;
        }

        double baseScore = Math.min(0.9, 0.3 + knowledge.size() * 0.15);
        double avgQuality = knowledge.stream()
            .mapToDouble(k -> (Double) k.getOrDefault("score", 0.5))
            .average()
            .orElse(0.5);

        return Math.round((baseScore + avgQuality) / 2 * 100.0) / 100.0;
    }

    /**
     * 生成模拟答案（待集成真实LLM）
     */
    private String generateMockAnswer(String question, List<Map<String, Object>> knowledge) {
        if (knowledge.isEmpty()) {
            return "抱歉，我暂时没有找到相关的知识来回答您的问题。请尝试换一种方式提问，或者稍后再试。";
        }

        StringBuilder answer = new StringBuilder();
        answer.append("根据知识库的资料，我来为您解答：\n\n");

        if (!knowledge.isEmpty()) {
            Map<String, Object> first = knowledge.get(0);
            @SuppressWarnings("unchecked")
            Map<String, Object> metadata = (Map<String, Object>) first.get("metadata");
            String title = (String) metadata.getOrDefault("title", "相关资料");

            answer.append("参考《").append(title).append("》：\n");
            String content = (String) first.get("content");
            if (content != null && content.length() > 200) {
                answer.append(content.substring(0, 200)).append("...\n\n");
            } else if (content != null) {
                answer.append(content).append("\n\n");
            }
        }

        answer.append("希望这个回答对您有帮助！如果需要更详细的信息，可以查看相关的知识文章。");
        return answer.toString();
    }
}
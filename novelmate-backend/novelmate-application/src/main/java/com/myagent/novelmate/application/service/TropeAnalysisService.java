package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.market.*;
import com.myagent.novelmate.domain.market.StoryTrope;
import com.myagent.novelmate.infrastructure.repository.StoryTropeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 套路分析服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TropeAnalysisService {

    private final StoryTropeRepository tropeRepository;

    // 套路关键词映射
    private static final Map<String, List<String>> TROPE_KEYWORDS = Map.of(
        "废柴开局", List.of("废柴", "废物", "无法修炼", "被退婚", "资质平庸"),
        "系统流", List.of("系统", "叮", "任务完成", "获得奖励", "升级"),
        "重生流", List.of("重生", "回到过去", "前世", "重来一次", "记忆"),
        "穿越流", List.of("穿越", "异世界", "异界", "来到这个世界", "灵魂穿越"),
        "无敌流", List.of("无敌", "最强", "天下第一", "秒杀", "碾压"),
        "退婚流", List.of("退婚", "休妻", "解除婚约", "悔婚"),
        "学院流", List.of("学院", "入学", "考试", "学员", "导师"),
        "签到流", List.of("签到", "打卡", "获得奖励", "连续签到")
    );

    /**
     * 获取热门套路
     */
    public List<StoryTropeResponse> getPopularTropes(String genre, int limit) {
        PageRequest pageable = PageRequest.of(0, limit);
        List<StoryTrope> tropes = genre != null
            ? tropeRepository.findByGenreOrderByPopularityScoreDesc(genre, pageable)
            : tropeRepository.findAllByOrderByPopularityScoreDesc(pageable);

        return tropes.stream().map(StoryTropeResponse::fromEntity).toList();
    }

    /**
     * 分析内容中的套路
     */
    public TropeAnalysisResult analyzeContentTropes(String content, String genre) {
        List<DetectedTrope> detected = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : TROPE_KEYWORDS.entrySet()) {
            String tropeName = entry.getKey();
            int count = 0;
            for (String keyword : entry.getValue()) {
                count += countOccurrences(content, keyword);
            }
            if (count >= 2) {
                detected.add(new DetectedTrope(
                    tropeName,
                    count,
                    Math.min(1.0, count / 5.0)
                ));
            }
        }

        // 计算原创度分数
        double originality = Math.max(0, 1.0 - detected.size() * 0.15);

        // 生成建议
        List<String> suggestions = new ArrayList<>();
        if (detected.size() >= 3) {
            suggestions.add("套路使用较多，建议增加创新元素");
        }
        if (detected.isEmpty()) {
            suggestions.add("未发现明显套路，原创度较高");
        }
        if (detected.stream().anyMatch(t -> t.tropeName().contains("系统"))) {
            suggestions.add("系统流套路较常见，可设计独特的系统规则");
        }

        return new TropeAnalysisResult(detected, Math.round(originality * 100.0) / 100.0, suggestions);
    }

    /**
     * 填充模拟数据
     */
    @Transactional
    public void seedMockData() {
        List<Object[]> tropesData = List.of(
            new Object[]{"废柴开局", "开局", "玄幻", "主角初始状态极差，被所有人看不起", 85.5, 1200, "rising",
                "[\"斗破苍穹\", \"武动乾坤\"]", "[\"废物\", \"退婚\", \"羞辱\"]", "[\"可调整为假废柴真大佬\"]"},
            new Object[]{"系统流", "金手指", "通用", "主角获得神秘系统帮助", 92.0, 2500, "stable",
                "[\"全职高手\", \"最强系统\"]", "[\"系统\", \"任务\", \"奖励\"]", "[\"可设计独特的系统规则\"]"},
            new Object[]{"重生流", "开局", "都市", "主角回到过去重新开始", 78.0, 980, "declining",
                "[\"重生之都市修仙\"]", "[\"重生\", \"前世\", \"回到\"]", "[\"可结合其他元素创新\"]"},
            new Object[]{"穿越流", "开局", "玄幻", "主角穿越到异世界", 88.0, 1800, "stable",
                "[\"庆余年\", \"赘婿\"]", "[\"穿越\", \"异世界\"]", "[\"可设计独特的穿越机制\"]"},
            new Object[]{"无敌流", "成长", "玄幻", "主角开局即无敌", 75.0, 850, "declining",
                "[\"帝霸\"]", "[\"无敌\", \"最强\"]", "[\"无敌需要有合理的限制\"]"}
        );

        for (Object[] data : tropesData) {
            StoryTrope trope = StoryTrope.builder()
                .tropeName((String) data[0])
                .category((String) data[1])
                .genre((String) data[2])
                .description((String) data[3])
                .popularityScore((Double) data[4])
                .usageCount((Integer) data[5])
                .trendDirection((String) data[6])
                .exampleWorks((String) data[7])
                .keyElements((String) data[8])
                .variationSuggestions((String) data[9])
                .build();
            tropeRepository.save(trope);
        }

        log.info("Mock trope data seeded");
    }

    private int countOccurrences(String content, String keyword) {
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf(keyword, idx)) != -1) {
            count++;
            idx += keyword.length();
        }
        return count;
    }
}
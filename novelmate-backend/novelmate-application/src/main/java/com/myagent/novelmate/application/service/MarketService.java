package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.market.*;
import com.myagent.novelmate.domain.market.*;
import com.myagent.novelmate.infrastructure.repository.HotWorkRepository;
import com.myagent.novelmate.infrastructure.repository.KeywordCloudRepository;
import com.myagent.novelmate.infrastructure.repository.MarketTrendRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * 市场洞察服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MarketService {

    private final MarketTrendRepository trendRepository;
    private final HotWorkRepository hotWorkRepository;
    private final KeywordCloudRepository keywordRepository;

    /**
     * 获取市场趋势
     */
    public List<MarketTrendResponse> getTrends(String genre, int limit) {
        PageRequest pageable = PageRequest.of(0, limit);
        List<MarketTrend> trends = genre != null
            ? trendRepository.findByGenreOrderByTrendScoreDescDataDateDesc(genre, pageable)
            : trendRepository.findAllByOrderByTrendScoreDescDataDateDesc(pageable);

        return trends.stream()
            .map(MarketTrendResponse::fromEntity)
            .toList();
    }

    /**
     * 获取热门作品
     */
    public List<HotWorkResponse> getHotWorks(String genre, int limit) {
        PageRequest pageable = PageRequest.of(0, limit);
        List<HotWork> works = genre != null
            ? hotWorkRepository.findByGenreOrderByHeatScoreDescRankingAsc(genre, pageable)
            : hotWorkRepository.findAllByOrderByHeatScoreDescRankingAsc(pageable);

        return works.stream()
            .map(HotWorkResponse::fromEntity)
            .toList();
    }

    /**
     * 获取关键词云
     */
    public KeywordCloudResponse getKeywordCloud(String genre) {
        PageRequest pageable = PageRequest.of(0, 50);
        List<KeywordCloud> keywords = genre != null
            ? keywordRepository.findByGenreOrderByFrequencyDesc(genre, pageable)
            : keywordRepository.findAllByOrderByFrequencyDesc(pageable);

        List<KeywordItem> items = keywords.stream()
            .map(kw -> new KeywordItem(kw.getKeyword(), kw.getFrequency(), kw.getTrend()))
            .toList();

        return new KeywordCloudResponse(
            genre != null ? genre : "all",
            items,
            Instant.now()
        );
    }

    /**
     * 获取市场概览
     */
    public MarketTrendSummary getMarketSummary() {
        List<Instant> latestDates = trendRepository.findLatestDataDate();
        if (latestDates.isEmpty()) {
            return new MarketTrendSummary(
                List.of(),
                List.of(),
                List.of(),
                "暂无市场数据"
            );
        }

        PageRequest pageable = PageRequest.of(0, 50);
        List<MarketTrend> trends = trendRepository.findAllByOrderByTrendScoreDescDataDateDesc(pageable);

        // 分析上升题材
        List<String> trending = trends.stream()
            .filter(t -> t.getWeekChange() != null && t.getWeekChange() > 0.1)
            .map(MarketTrend::getGenre)
            .distinct()
            .limit(5)
            .toList();

        // 分析下降题材
        List<String> declining = trends.stream()
            .filter(t -> t.getWeekChange() != null && t.getWeekChange() < -0.1)
            .map(MarketTrend::getGenre)
            .distinct()
            .limit(5)
            .toList();

        // 热门关键词
        List<Object[]> topKeywords = keywordRepository.findTopKeywords(PageRequest.of(0, 10));
        List<String> hotKeywords = topKeywords.stream()
            .map(row -> (String) row[0])
            .toList();

        return new MarketTrendSummary(
            trending,
            declining,
            hotKeywords,
            generateInsights(trends)
        );
    }

    /**
     * 生成市场洞察
     */
    private String generateInsights(List<MarketTrend> trends) {
        if (trends.isEmpty()) {
            return "暂无足够数据生成洞察";
        }

        String topGenre = trends.get(0).getGenre();
        double avgTrend = trends.stream().mapToDouble(MarketTrend::getTrendScore).average().orElse(0);

        return String.format("当前市场热度最高的题材是%s，平均趋势分数为%.1f。建议关注新兴题材的创作机会。",
            topGenre, avgTrend);
    }

    // ==================== 数据填充（开发环境用） ====================

    /**
     * 填充模拟数据
     */
    @Transactional
    public void seedMockData() {
        log.info("Seeding mock market data...");
        Instant baseDate = Instant.now();
        Random random = new Random();

        List<String> genres = List.of("玄幻", "仙侠", "都市", "历史", "科幻", "游戏", "言情", "悬疑");

        // 填充趋势数据
        for (String genre : genres) {
            MarketTrend trend = MarketTrend.builder()
                .genre(genre)
                .trendScore(50 + random.nextDouble() * 50)
                .heatValue(1000 + random.nextInt(9000))
                .weekChange(-0.3 + random.nextDouble() * 0.8)
                .monthChange(-0.5 + random.nextDouble() * 1.3)
                .description(genre + "题材市场趋势分析")
                .keywords("[\"修炼\", \"冒险\", \"成长\"]")
                .dataDate(baseDate)
                .build();
            trendRepository.save(trend);
        }

        // 填充热门作品
        List<String[]> hotWorksData = List.of(
            new String[]{"斗破苍穹", "天蚕土豆", "玄幻"},
            new String[]{"凡人修仙传", "忘语", "仙侠"},
            new String[]{"全职高手", "蝴蝶蓝", "游戏"},
            new String[]{"诡秘之主", "爱潜水的乌贼", "玄幻"},
            new String[]{"大王饶命", "会说话的肘子", "都市"},
            new String[]{"庆余年", "猫腻", "历史"},
            new String[]{"三体", "刘慈欣", "科幻"},
            new String[]{"盗墓笔记", "南派三叔", "悬疑"}
        );

        int ranking = 1;
        for (String[] work : hotWorksData) {
            HotWork hotWork = HotWork.builder()
                .title(work[0])
                .author(work[1])
                .genre(work[2])
                .platform("起点中文网")
                .heatScore(5000 + random.nextInt(5000))
                .wordCount(1000000 + random.nextInt(4000000))
                .chapterCount(500 + random.nextInt(1500))
                .ranking(ranking++)
                .dataDate(baseDate)
                .build();
            hotWorkRepository.save(hotWork);
        }

        // 填充关键词
        List<String[]> keywordsData = List.of(
            new String[]{"系统", "玄幻", "500", "0.8"},
            new String[]{"修仙", "仙侠", "450", "0.7"},
            new String[]{"重生", "都市", "400", "0.6"},
            new String[]{"穿越", "历史", "380", "0.5"},
            new String[]{"机甲", "科幻", "300", "0.4"},
            new String[]{"游戏", "游戏", "350", "0.6"},
            new String[]{"甜宠", "言情", "320", "0.7"},
            new String[]{"推理", "悬疑", "280", "0.5"}
        );

        for (String[] kwData : keywordsData) {
            KeywordCloud kw = KeywordCloud.builder()
                .keyword(kwData[0])
                .genre(kwData[1])
                .frequency(Integer.parseInt(kwData[2]))
                .trend(Double.parseDouble(kwData[3]))
                .category("设定")
                .dataDate(baseDate)
                .build();
            keywordRepository.save(kw);
        }

        log.info("Mock market data seeded successfully");
    }
}
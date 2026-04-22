package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.market.*;
import com.myagent.novelmate.domain.market.ReaderProfile;
import com.myagent.novelmate.infrastructure.repository.ReaderProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 读者分析服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReaderAnalysisService {

    private final ReaderProfileRepository profileRepository;

    /**
     * 获取读者画像列表
     */
    public List<ReaderProfileResponse> getReaderProfiles(String genre, int limit) {
        PageRequest pageable = PageRequest.of(0, limit);
        List<ReaderProfile> profiles = genre != null
            ? profileRepository.findByGenreOrderByEngagementScoreDesc(genre, pageable)
            : profileRepository.findAllByOrderByEngagementScoreDesc(pageable);

        return profiles.stream().map(ReaderProfileResponse::fromEntity).toList();
    }

    /**
     * 获取读者洞察
     */
    public ReaderInsightResponse getReaderInsights(String genre) {
        Optional<ReaderProfile> profileOpt = profileRepository.findFirstByGenreOrderByDataDateDesc(genre);

        if (profileOpt.isEmpty()) {
            return generateDefaultInsights(genre);
        }

        ReaderProfile profile = profileOpt.get();

        return new ReaderInsightResponse(
            profile.getAgeGroup() + "-" + profile.getGenderRatio(),
            profile.getPeakReadingTime(),
            parseJsonArray(profile.getReadingPreference()),
            getRetentionFactors(profile),
            getMonetizationTips(profile)
        );
    }

    /**
     * 生成默认洞察
     */
    private ReaderInsightResponse generateDefaultInsights(String genre) {
        Map<String, Object[]> defaultInsights = Map.of(
            "玄幻", new Object[]{"18-24 岁男性", List.of("升级", "热血", "冒险"), List.of("节奏紧凑", "爽点密集"), List.of("早期付费点", "章节解锁")},
            "都市", new Object[]{"25-30 岁男性", List.of("职场", "商战", "感情"), List.of("代入感强", "现实共鸣"), List.of("会员订阅", "打赏功能")},
            "言情", new Object[]{"18-30 岁女性", List.of("甜宠", "虐恋", "成长"), List.of("情感细腻", "角色魅力"), List.of("番外付费", "实体书")},
            "悬疑", new Object[]{"22-35 岁男性", List.of("推理", "犯罪", "心理"), List.of("剧情紧凑", "逻辑严密"), List.of("付费阅读", "有声版权")}
        );

        Object[] insight = defaultInsights.getOrDefault(genre, defaultInsights.get("玄幻"));
        return new ReaderInsightResponse(
            (String) insight[0],
            "晚间活跃",
            (List<String>) insight[1],
            (List<String>) insight[2],
            (List<String>) insight[3]
        );
    }

    /**
     * 获取留存因素
     */
    private List<String> getRetentionFactors(ReaderProfile profile) {
        List<String> factors = new ArrayList<>();
        if (profile.getEngagementScore() != null && profile.getEngagementScore() > 70) {
            factors.add("高参与度内容特征");
        }
        if (profile.getAvgSessionDuration() != null && profile.getAvgSessionDuration() > 30) {
            factors.add("长时阅读内容");
        }
        factors.add("定期更新");
        factors.add("互动社区");
        return factors;
    }

    /**
     * 获取变现建议
     */
    private List<String> getMonetizationTips(ReaderProfile profile) {
        List<String> tips = new ArrayList<>();
        if ("high".equals(profile.getPaymentWillingness())) {
            tips.add("可设置高级付费内容");
        } else if ("low".equals(profile.getPaymentWillingness())) {
            tips.add("优先积累免费用户");
        }
        tips.add("多样化付费方式");
        tips.add("会员专属福利");
        return tips;
    }

    /**
     * 填充模拟数据
     */
    @Transactional
    public void seedMockData() {
        List<Object[]> profilesData = List.of(
            new Object[]{"玄幻", "18-24 岁", "male:75%/female:25%", "[\"升级\", \"热血\", \"冒险\", \"战斗\"]", "20:00-23:00", 45, "low", 78.5, "3000-5000 字", "medium", "2026-04-01", 5000, 0.85},
            new Object[]{"都市", "25-30 岁", "male:60%/female:40%", "[\"职场\", \"商战\", \"感情\", \"生活\"]", "21:00-24:00", 35, "medium", 65.0, "2000-4000 字", "high", "2026-04-01", 3500, 0.80},
            new Object[]{"言情", "18-30 岁", "male:15%/female:85%", "[\"甜宠\", \"虐恋\", \"成长\", \"家庭\"]", "全天", 50, "low", 82.0, "2000-3500 字", "high", "2026-04-01", 4200, 0.88},
            new Object[]{"悬疑", "22-35 岁", "male:55%/female:45%", "[\"推理\", \"犯罪\", \"心理\", \"反转\"]", "22:00-01:00", 60, "medium", 70.5, "4000-6000 字", "medium", "2026-04-01", 2800, 0.75}
        );

        for (Object[] data : profilesData) {
            ReaderProfile profile = ReaderProfile.builder()
                .genre((String) data[0])
                .ageGroup((String) data[1])
                .genderRatio((String) data[2])
                .readingPreference((String) data[3])
                .peakReadingTime((String) data[4])
                .avgSessionDuration((Integer) data[5])
                .churnRisk((String) data[6])
                .engagementScore((Double) data[7])
                .preferredChapterLength((String) data[8])
                .paymentWillingness((String) data[9])
                .dataDate((String) data[10])
                .sampleSize((Integer) data[11])
                .confidenceLevel((Double) data[12])
                .build();
            profileRepository.save(profile);
        }

        log.info("Mock reader profile data seeded");
    }

    private List<String> parseJsonArray(String json) {
        if (json == null || json.length() < 2) return List.of();
        try {
            String content = json.substring(1, json.length() - 1);
            return List.of(content.split(",\\s*"));
        } catch (Exception e) {
            return List.of();
        }
    }
}
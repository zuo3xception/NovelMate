package com.myagent.novelmate.application.service;

import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.character.CharacterAppearance;
import com.myagent.novelmate.domain.character.CharacterRelationship;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.foreshadowing.Foreshadowing;
import com.myagent.novelmate.domain.foreshadowing.ForeshadowingStatus;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.novel.NovelStatus;
import com.myagent.novelmate.domain.outline.Outline;
import com.myagent.novelmate.domain.timeline.Timeline;
import com.myagent.novelmate.domain.volume.Volume;
import com.myagent.novelmate.domain.world.WorldElement;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AI 提示词构建器
 * 负责组装完整的续写、扩写等提示词
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AIPromptBuilder {

    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final VolumeRepository volumeRepository;
    private final CharacterRepository characterRepository;
    private final CharacterAppearanceRepository characterAppearanceRepository;
    private final CharacterRelationshipRepository characterRelationshipRepository;
    private final OutlineRepository outlineRepository;
    private final WorldElementRepository worldElementRepository;
    private final ForeshadowingRepository foreshadowingRepository;
    private final TimelineRepository timelineRepository;

    /**
     * 构建续写提示词（包含完整上下文）
     * @param novelId 小说ID
     * @param chapterId 章节ID
     * @param targetWordCount 目标字数
     * @param stylePreference 风格偏好
     * @param participatingCharacterIds 参与角色ID列表（可选）
     * @param plotSummary 剧情梗概（可选）
     */
    @Transactional(readOnly = true)
    public String buildContinuePrompt(Long novelId, Long chapterId, int targetWordCount,
                                       String stylePreference, List<Long> participatingCharacterIds,
                                       String plotSummary) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new IllegalArgumentException("小说不存在: " + novelId));

        Chapter currentChapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new IllegalArgumentException("章节不存在: " + chapterId));

        StringBuilder prompt = new StringBuilder();

        // ========== 1. 小说基本信息 ==========
        prompt.append("# 小说基本信息\n\n");
        prompt.append("- **书名**：").append(novel.getTitle()).append("\n");
        if (novel.getGenre() != null) {
            prompt.append("- **类型**：").append(novel.getGenre()).append("\n");
        }
        if (novel.getSynopsis() != null && !novel.getSynopsis().isEmpty()) {
            String synopsis = truncate(novel.getSynopsis(), 500);
            prompt.append("- **简介**：").append(synopsis).append("\n");
        }
        // 使用实际状态而非硬编码
        prompt.append("- **状态**：").append(getNovelStatusText(novel.getStatus())).append("\n");
        prompt.append("- **当前进度**：已写约").append(novel.getCurrentWordCount()).append("字\n\n");

        // ========== 2. 当前卷信息 ==========
        if (currentChapter.getVolume() != null) {
            Volume volume = currentChapter.getVolume();
            prompt.append("# 当前卷信息\n\n");
            prompt.append("- **卷名**：第").append(volume.getVolumeNumber()).append("卷 - ").append(volume.getTitle()).append("\n");
            if (volume.getDescription() != null && !volume.getDescription().isEmpty()) {
                prompt.append("- **卷简介**：").append(truncate(volume.getDescription(), 300)).append("\n");
            }
            prompt.append("\n");
        }

        // ========== 3. 当前章节信息 ==========
        prompt.append("# 当前章节\n\n");
        prompt.append("- **章节名**：第").append(currentChapter.getChapterNumber()).append("章 - ")
                .append(currentChapter.getTitle()).append("\n");
        prompt.append("- **状态**：").append(getStatusText(currentChapter.getStatus())).append("\n");
        prompt.append("- **字数**：").append(currentChapter.getWordCount()).append("字\n\n");

        // ========== 4. 相关大纲（卷大纲、章节大纲） ==========
        List<Outline> outlines = outlineRepository.findByNovelIdWithChildren(novelId);
        if (!outlines.isEmpty()) {
            prompt.append("# 大纲规划\n\n");

            // 查找与当前章节相关的大纲
            Outline chapterOutline = findRelatedOutline(outlines, currentChapter.getChapterNumber());
            Outline volumeOutline = findParentOutline(outlines, chapterOutline);

            if (volumeOutline != null) {
                prompt.append("## 卷大纲\n");
                prompt.append("- **标题**：").append(volumeOutline.getTitle()).append("\n");
                if (volumeOutline.getContent() != null) {
                    prompt.append("- **内容**：").append(truncate(volumeOutline.getContent(), 400)).append("\n");
                }
                prompt.append("\n");
            }

            if (chapterOutline != null) {
                prompt.append("## 本章大纲\n");
                prompt.append("- **标题**：").append(chapterOutline.getTitle()).append("\n");
                if (chapterOutline.getContent() != null) {
                    prompt.append("- **内容**：").append(truncate(chapterOutline.getContent(), 300)).append("\n");
                }
                prompt.append("\n");
            }
        }

        // ========== 5. 本章节涉及的人物 ==========
        List<CharacterAppearance> appearances = characterAppearanceRepository.findByChapterId(chapterId);
        if (!appearances.isEmpty()) {
            prompt.append("# 本章出场人物\n\n");

            for (CharacterAppearance appearance : appearances) {
                Character character = appearance.getCharacter();
                String appearanceType = appearance.getAppearanceType() != null
                        ? appearance.getAppearanceType() : "出场";

                prompt.append("## ").append(character.getName()).append("\n");
                prompt.append("- **出场类型**：").append(getAppearanceTypeText(appearanceType)).append("\n");

                if (character.getIdentity() != null) {
                    prompt.append("- **身份**：").append(character.getIdentity()).append("\n");
                }
                if (character.getPersonality() != null) {
                    prompt.append("- **性格**：").append(truncate(character.getPersonality(), 100)).append("\n");
                }
                if (character.getBackground() != null) {
                    prompt.append("- **背景**：").append(truncate(character.getBackground(), 100)).append("\n");
                }
                if (appearance.getPlotSummary() != null) {
                    prompt.append("- **本章剧情**：").append(truncate(appearance.getPlotSummary(), 100)).append("\n");
                }
                prompt.append("\n");
            }
        }

        // ========== 5.1 用户指定的参与角色（如果提供） ==========
        if (participatingCharacterIds != null && !participatingCharacterIds.isEmpty()) {
            prompt.append("# 续写参与角色（用户指定）\n\n");
            for (Long characterId : participatingCharacterIds) {
                Character character = characterRepository.findById(characterId).orElse(null);
                if (character != null) {
                    prompt.append("## ").append(character.getName()).append("\n");
                    if (character.getIdentity() != null) {
                        prompt.append("- **身份**：").append(character.getIdentity()).append("\n");
                    }
                    if (character.getPersonality() != null) {
                        prompt.append("- **性格**：").append(character.getPersonality()).append("\n");
                    }
                    if (character.getBackground() != null) {
                        prompt.append("- **背景**：").append(truncate(character.getBackground(), 150)).append("\n");
                    }

                    // 获取角色关系
                    List<CharacterRelationship> relationships = characterRelationshipRepository.findByCharacterId(characterId);
                    if (!relationships.isEmpty()) {
                        prompt.append("- **人物关系**：\n");
                        for (CharacterRelationship rel : relationships.stream().limit(5).toList()) {
                            Character related = rel.getRelatedCharacter();
                            prompt.append("  - 与").append(related.getName()).append("：")
                                    .append(rel.getRelationshipType()).append("\n");
                        }
                    }
                    prompt.append("\n");
                }
            }
        }

        // ========== 5.2 用户指定的剧情梗概（如果提供） ==========
        if (plotSummary != null && !plotSummary.isEmpty()) {
            prompt.append("# 续写剧情梗概（用户指定）\n\n");
            prompt.append(plotSummary).append("\n\n");
        }

        // ========== 5.3 世界观元素 ==========
        List<WorldElement> worldElements = worldElementRepository.findByNovelIdOrdered(novelId);
        if (!worldElements.isEmpty()) {
            prompt.append("# 世界观设定\n\n");
            for (WorldElement element : worldElements.stream().limit(10).toList()) {
                prompt.append("- **").append(element.getName()).append("**（")
                        .append(element.getType().name()).append("）\n");
                if (element.getDescription() != null) {
                    prompt.append("  ").append(truncate(element.getDescription(), 100)).append("\n");
                }
            }
            prompt.append("\n");
        }

        // ========== 5.4 未揭示的伏笔 ==========
        List<Foreshadowing> pendingForeshadowings = foreshadowingRepository
                .findByNovelIdAndStatusOrderByImportanceDesc(novelId, ForeshadowingStatus.PLANTED);
        if (!pendingForeshadowings.isEmpty()) {
            prompt.append("# 待揭示伏笔\n\n");
            prompt.append("以下伏笔已埋设但尚未揭示，续写时可考虑呼应：\n\n");
            for (Foreshadowing fw : pendingForeshadowings.stream().limit(5).toList()) {
                prompt.append("- **").append(fw.getName()).append("**（")
                        .append(fw.getImportance().name()).append("级）\n");
                if (fw.getContent() != null) {
                    prompt.append("  ").append(truncate(fw.getContent(), 80)).append("\n");
                }
            }
            prompt.append("\n");
        }

        // ========== 5.5 重要时间线 ==========
        List<Timeline> timelines = timelineRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        if (!timelines.isEmpty()) {
            prompt.append("# 时间线参考\n\n");
            for (Timeline tl : timelines.stream().limit(3).toList()) {
                prompt.append("- **").append(tl.getName()).append("**（")
                        .append(tl.getTimelineType().name()).append("）\n");
                if (tl.getDescription() != null) {
                    prompt.append("  ").append(truncate(tl.getDescription(), 80)).append("\n");
                }
            }
            prompt.append("\n");
        }

        // ========== 6. 上下文剧情（前几章摘要 + 当前章节末尾） ==========
        prompt.append("# 上下文剧情\n\n");

        // 获取前3章内容作为背景
        List<Chapter> previousChapters = getPreviousChapters(novelId, currentChapter.getChapterNumber(), 3);
        if (!previousChapters.isEmpty()) {
            prompt.append("## 前几章概要\n");
            for (Chapter prev : previousChapters) {
                String summary = generateChapterSummary(prev);
                prompt.append("- 第").append(prev.getChapterNumber()).append("章《").append(prev.getTitle()).append("》：")
                        .append(summary).append("\n");
            }
            prompt.append("\n");
        }

        // 当前章节末尾内容（作为续写的衔接点）
        String currentContent = currentChapter.getContent();
        if (currentContent != null && !currentContent.isEmpty()) {
            prompt.append("## 当前章节末尾内容（续写起点）\n");
            String tailContent = getTailContent(currentContent, 800);
            prompt.append("```\n").append(tailContent).append("\n```\n\n");
        }

        // ========== 7. 续写要求 ==========
        prompt.append("# 续写要求\n\n");
        prompt.append("请基于以上信息，续写本章节后续内容：\n\n");
        prompt.append("1. **目标字数**：约").append(targetWordCount).append("字\n");
        prompt.append("2. **风格要求**：保持原文风格和语气\n");
        prompt.append("3. **情节要求**：情节发展自然连贯，符合大纲走向\n");
        prompt.append("4. **角色要求**：符合已出场人物的设定和性格\n");
        prompt.append("5. **一致性要求**：与前文剧情保持连贯，不出现矛盾\n");

        if (stylePreference != null && !stylePreference.isEmpty()) {
            prompt.append("6. **特殊要求**：").append(stylePreference).append("\n");
        }

        prompt.append("\n**注意事项**：\n");
        prompt.append("- 不要重复前文已写的内容\n");
        prompt.append("- 不要改变已有角色的性格设定\n");
        prompt.append("- 不要破坏已埋下的伏笔\n");
        prompt.append("- 保持故事节奏和文风的一致性\n\n");

        prompt.append("---\n\n**请开始续写**：");

        return prompt.toString();
    }

    /**
     * 构建扩写提示词
     */
    @Transactional(readOnly = true)
    public String buildExpandPrompt(Long chapterId, String paragraphText, int targetWordCount, String expansionDirection) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new IllegalArgumentException("章节不存在: " + chapterId));

        Novel novel = chapter.getNovel();

        StringBuilder prompt = new StringBuilder();

        // 基本信息
        prompt.append("# 小说信息\n\n");
        prompt.append("- **书名**：").append(novel.getTitle()).append("\n");
        if (novel.getGenre() != null) {
            prompt.append("- **类型**：").append(novel.getGenre()).append("\n");
        }
        prompt.append("- **当前章节**：第").append(chapter.getChapterNumber()).append("章《").append(chapter.getTitle()).append("》\n\n");

        // 章节上下文（段落前后的内容）
        String fullContent = chapter.getContent();
        if (fullContent != null && fullContent.contains(paragraphText)) {
            prompt.append("# 扩写段落上下文\n\n");

            int paragraphStart = fullContent.indexOf(paragraphText);
            String beforeContext = fullContent.substring(0, Math.min(paragraphStart, 200));
            String afterContext = "";
            int paragraphEnd = paragraphStart + paragraphText.length();
            if (paragraphEnd < fullContent.length()) {
                afterContext = fullContent.substring(paragraphEnd, Math.min(paragraphEnd + 200, fullContent.length()));
            }

            if (!beforeContext.isEmpty()) {
                prompt.append("**前文**：...").append(truncate(beforeContext, 150)).append("\n");
            }
            prompt.append("\n");
        }

        // 待扩写段落
        prompt.append("# 待扩写段落\n\n");
        prompt.append("```\n").append(paragraphText).append("\n```\n\n");

        // 扩写要求
        prompt.append("# 扩写要求\n\n");
        prompt.append("- **目标字数**：从约").append(paragraphText.length()).append("字扩写到约").append(targetWordCount).append("字\n");
        prompt.append("- **扩写方向**：").append(expansionDirection != null ? expansionDirection : "增加细节描写和情感渲染").append("\n");
        prompt.append("- **保持核心**：不改变原文的核心意思和情节走向\n");
        prompt.append("- **风格一致**：保持原文的语言风格\n\n");

        prompt.append("**请开始扩写**：");

        return prompt.toString();
    }

    // ========== 辅助方法 ==========

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "...";
    }

    private String getStatusText(com.myagent.novelmate.domain.chapter.ChapterStatus status) {
        return switch (status) {
            case DRAFT -> "草稿";
            case WRITTEN -> "已写完";
            case REVISED -> "已修订";
            default -> status.name();
        };
    }

    private String getNovelStatusText(NovelStatus status) {
        return switch (status) {
            case DRAFT -> "草稿";
            case ONGOING -> "连载中";
            case COMPLETED -> "已完结";
            case PAUSED -> "已暂停";
            default -> status.name();
        };
    }

    private String getAppearanceTypeText(String type) {
        return switch (type) {
            case "MAIN" -> "主要出场";
            case "SUPPORTING" -> "次要出场";
            case "MENTIONED" -> "被提及";
            default -> type;
        };
    }

    private List<Chapter> getPreviousChapters(Long novelId, int currentChapterNumber, int count) {
        List<Chapter> allChapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);

        List<Chapter> previous = new ArrayList<>();
        for (Chapter ch : allChapters) {
            if (ch.getChapterNumber() < currentChapterNumber) {
                previous.add(ch);
            }
        }

        // 取最近count章
        if (previous.size() > count) {
            previous = previous.subList(previous.size() - count, previous.size());
        }

        return previous;
    }

    private String generateChapterSummary(Chapter chapter) {
        String content = chapter.getContent();
        if (content == null || content.isEmpty()) {
            return "（无内容）";
        }

        // 去除HTML标签后生成简短摘要（取前150字）
        String plainText = content.replaceAll("<[^>]*>", "");
        return truncate(plainText, 150);
    }

    private String getTailContent(String content, int length) {
        // 去除HTML标签
        String plainText = content.replaceAll("<[^>]*>", "");

        if (plainText.length() <= length) {
            return plainText;
        }

        return plainText.substring(plainText.length() - length);
    }

    private Outline findRelatedOutline(List<Outline> outlines, int chapterNumber) {
        for (Outline outline : outlines) {
            if (outline.getStartChapterNumber() != null && outline.getEndChapterNumber() != null) {
                if (chapterNumber >= outline.getStartChapterNumber() && chapterNumber <= outline.getEndChapterNumber()) {
                    return outline;
                }
            }
        }

        // 查找子节点
        for (Outline outline : outlines) {
            if (outline.getChildren() != null) {
                Outline found = findRelatedOutline(outline.getChildren(), chapterNumber);
                if (found != null) return found;
            }
        }

        return null;
    }

    private Outline findParentOutline(List<Outline> outlines, Outline child) {
        if (child == null) return null;

        for (Outline outline : outlines) {
            if (outline.getChildren() != null && outline.getChildren().contains(child)) {
                return outline;
            }
        }
        return null;
    }
}
package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.outline.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.common.exception.UnauthorizedAccessException;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.outline.Outline;
import com.myagent.novelmate.domain.outline.OutlineType;
import com.myagent.novelmate.infrastructure.repository.CharacterRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import com.myagent.novelmate.infrastructure.repository.OutlineCharacterRepository;
import com.myagent.novelmate.infrastructure.repository.OutlineRepository;
import com.myagent.novelmate.infrastructure.repository.VolumeRepository;
import com.myagent.novelmate.domain.volume.Volume;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OutlineService {

    private final OutlineRepository outlineRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;
    private final VolumeRepository volumeRepository;
    private final OutlineCharacterRepository outlineCharacterRepository;

    /**
     * 验证小说所有权
     */
    private Novel validateNovelOwnership(Long novelId, Long userId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        if (!novel.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("无权访问该小说");
        }
        return novel;
    }

    /**
     * 验证大纲所有权
     */
    private Outline validateOutlineOwnership(Long outlineId, Long userId) {
        Outline outline = outlineRepository.findById(outlineId)
                .orElseThrow(() -> new ResourceNotFoundException("大纲不存在: " + outlineId));

        if (!outline.getNovel().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("无权访问该大纲");
        }
        return outline;
    }

    @Transactional(readOnly = true)
    public List<OutlineResponse> listOutlines(Long userId, Long novelId) {
        validateNovelOwnership(novelId, userId);
        return outlineRepository.findByNovelIdWithChildren(novelId)
                .stream()
                .filter(o -> o.getParent() == null)
                .map(OutlineResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OutlineResponse> getChildOutlines(Long userId, Long parentId) {
        Outline parent = validateOutlineOwnership(parentId, userId);
        return outlineRepository.findByParentIdOrderBySortOrderAsc(parentId)
                .stream()
                .map(OutlineResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public OutlineResponse getOutline(Long userId, Long outlineId) {
        Outline outline = validateOutlineOwnership(outlineId, userId);
        return OutlineResponse.fromEntity(outline);
    }

    public OutlineResponse createOutline(Long userId, Long novelId, OutlineCreateRequest request) {
        Novel novel = validateNovelOwnership(novelId, userId);

        Outline parent = null;
        if (request.parentId() != null) {
            parent = outlineRepository.findById(request.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("父节点不存在: " + request.parentId()));

            // 验证父节点属于同一小说
            if (!parent.getNovel().getId().equals(novelId)) {
                throw new UnauthorizedAccessException("父节点不属于同一小说");
            }
        }

        // 处理卷关联
        Volume volume = null;
        if (request.volumeId() != null) {
            volume = volumeRepository.findById(request.volumeId())
                    .orElseThrow(() -> new ResourceNotFoundException("卷不存在: " + request.volumeId()));
            if (!volume.getNovel().getId().equals(novelId)) {
                throw new UnauthorizedAccessException("卷不属于同一小说");
            }
        }

        // 自动推断类型: parentId为null → VOLUME, 否则 → CHAPTER_GROUP
        OutlineType inferredType = parent == null ? OutlineType.VOLUME : OutlineType.CHAPTER_GROUP;

        Outline outline = Outline.builder()
                .novel(novel)
                .parent(parent)
                .volume(volume)
                .type(inferredType)
                .title(request.title())
                .content(request.content())
                .sortOrder(request.sortOrder())
                .startChapterNumber(request.startChapterNumber())
                .endChapterNumber(request.endChapterNumber())
                .build();

        // 处理角色关联
        if (request.characterIds() != null && !request.characterIds().isEmpty()) {
            for (Long characterId : request.characterIds()) {
                Character character = characterRepository.findById(characterId)
                        .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));
                if (!character.getNovel().getId().equals(novelId)) {
                    throw new UnauthorizedAccessException("角色不属于同一小说");
                }
                outline.addCharacter(character);
            }
        }

        Outline saved = outlineRepository.save(outline);
        log.info("Outline created for novel {}: {} by user {}", novelId, saved.getTitle(), userId);

        return OutlineResponse.fromEntity(saved);
    }

    public OutlineResponse updateOutline(Long userId, Long outlineId, OutlineUpdateRequest request) {
        Outline outline = validateOutlineOwnership(outlineId, userId);

        if (request.title() != null) outline.setTitle(request.title());
        if (request.content() != null) outline.setContent(request.content());
        if (request.sortOrder() != null) outline.setSortOrder(request.sortOrder());
        if (request.startChapterNumber() != null) outline.setStartChapterNumber(request.startChapterNumber());
        if (request.endChapterNumber() != null) outline.setEndChapterNumber(request.endChapterNumber());

        // 处理卷关联更新
        if (request.volumeId() != null) {
            Volume volume = volumeRepository.findById(request.volumeId())
                    .orElseThrow(() -> new ResourceNotFoundException("卷不存在: " + request.volumeId()));
            if (!volume.getNovel().getId().equals(outline.getNovel().getId())) {
                throw new UnauthorizedAccessException("卷不属于同一小说");
            }
            outline.setVolume(volume);
        }

        // 处理角色关联更新（增量更新：只添加新的，删除不在列表中的）
        if (request.characterIds() != null) {
            // 获取当前已有的角色ID列表
            List<Long> existingCharacterIds = outline.getOutlineCharacters().stream()
                    .map(oc -> oc.getCharacter().getId())
                    .toList();

            List<Long> newCharacterIds = request.characterIds();

            // 删除不在新列表中的角色关联
            List<Long> toRemove = existingCharacterIds.stream()
                    .filter(id -> !newCharacterIds.contains(id))
                    .toList();
            for (Long characterId : toRemove) {
                outlineCharacterRepository.deleteByOutlineIdAndCharacterId(outlineId, characterId);
            }
            // 从内存列表中也移除
            outline.getOutlineCharacters().removeIf(oc -> toRemove.contains(oc.getCharacter().getId()));

            // 添加新列表中但还不存在的角色关联
            List<Long> toAdd = newCharacterIds.stream()
                    .filter(id -> !existingCharacterIds.contains(id))
                    .toList();
            for (Long characterId : toAdd) {
                Character character = characterRepository.findById(characterId)
                        .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));
                if (!character.getNovel().getId().equals(outline.getNovel().getId())) {
                    throw new UnauthorizedAccessException("角色不属于同一小说");
                }
                outline.addCharacter(character);
            }
        }

        Outline updated = outlineRepository.save(outline);
        log.info("Outline updated: {} by user {}", outlineId, userId);
        return OutlineResponse.fromEntity(updated);
    }

    public void deleteOutline(Long userId, Long outlineId) {
        validateOutlineOwnership(outlineId, userId);
        outlineRepository.deleteById(outlineId);
        log.info("Outline deleted: {} by user {}", outlineId, userId);
    }

    // ==================== 拖拽调整顺序 (FR-053) ====================

    public OutlineResponse moveOutline(Long userId, Long outlineId, Integer newSortOrder, Long newParentId) {
        Outline outline = validateOutlineOwnership(outlineId, userId);

        // 处理父节点变化
        if (newParentId != null) {
            if (newParentId.equals(outlineId)) {
                throw new IllegalArgumentException("不能将节点移动到自己下面");
            }
            Outline newParent = outlineRepository.findById(newParentId)
                    .orElseThrow(() -> new ResourceNotFoundException("父节点不存在: " + newParentId));

            // 验证父节点属于同一小说
            if (!newParent.getNovel().getId().equals(outline.getNovel().getId())) {
                throw new UnauthorizedAccessException("父节点不属于同一小说");
            }
            outline.setParent(newParent);
        }

        // 处理排序
        outline.setSortOrder(newSortOrder);

        Outline updated = outlineRepository.save(outline);
        log.info("Outline moved: {} to position {} under parent {} by user {}",
                outlineId, newSortOrder, newParentId, userId);

        return OutlineResponse.fromEntity(updated);
    }

    // ==================== 章节关联 (FR-055) ====================

    public OutlineResponse linkChapters(Long userId, Long outlineId, Integer startChapter, Integer endChapter) {
        Outline outline = validateOutlineOwnership(outlineId, userId);

        outline.setStartChapterNumber(startChapter);
        outline.setEndChapterNumber(endChapter);

        Outline updated = outlineRepository.save(outline);
        log.info("Outline chapters linked: {} to chapters {}-{} by user {}",
                outlineId, startChapter, endChapter, userId);

        return OutlineResponse.fromEntity(updated);
    }
}
package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.visualization.*;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.character.CharacterRelationship;
import com.myagent.novelmate.domain.world.WorldElement;
import com.myagent.novelmate.infrastructure.repository.CharacterRelationshipRepository;
import com.myagent.novelmate.infrastructure.repository.CharacterRepository;
import com.myagent.novelmate.infrastructure.repository.WorldElementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class VisualizationService {

    private final CharacterRepository characterRepository;
    private final CharacterRelationshipRepository relationshipRepository;
    private final WorldElementRepository worldElementRepository;

    @Transactional(readOnly = true)
    public WorldRelationGraphResponse generateWorldRelationGraph(Long novelId) {
        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        List<WorldElement> elements = worldElementRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        List<GraphNode> nodes = new ArrayList<>();
        List<GraphEdge> edges = new ArrayList<>();

        // 添加角色节点
        for (Character c : characters) {
            nodes.add(new GraphNode(
                    c.getId(),
                    c.getName(),
                    "character",
                    "characters",
                    null,
                    null
            ));
        }

        // 添加世界观元素节点
        for (WorldElement e : elements) {
            nodes.add(new GraphNode(
                    e.getId() + 100000,  // 偏移ID避免冲突
                    e.getName(),
                    "world_element",
                    e.getType() != null ? e.getType().name().toLowerCase() : "other",
                    null,
                    null
            ));
        }

        // 添加角色关系边
        for (Character c : characters) {
            List<CharacterRelationship> rels = relationshipRepository.findByCharacterId(c.getId());
            for (CharacterRelationship r : rels) {
                edges.add(new GraphEdge(
                        c.getId(),
                        r.getRelatedCharacter().getId(),
                        r.getRelationshipType(),
                        "relationship",
                        1
                ));
            }
        }

        return new WorldRelationGraphResponse(nodes, edges, "force-directed");
    }
}
package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.artifact.Artifact;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.cultivation.CharacterCultivation;
import com.myagent.novelmate.domain.cultivation.CultivationRealm;
import com.myagent.novelmate.domain.system.CharacterStat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * 角色完整属性面板响应 (FR-106)
 * 包含角色的所有属性信息：基础信息、数值属性、修炼境界、法宝装备
 */
public record CharacterAttributePanelResponse(
    Long characterId,
    Long novelId,
    String characterName,
    String age,
    String gender,
    String identity,
    String personality,
    String appearance,
    String background,
    String avatar,
    Instant createdAt,
    Instant updatedAt,
    // 数值属性
    List<StatValue> stats,
    // 修炼信息
    CultivationInfo cultivation,
    // 法宝装备
    List<ArtifactInfo> artifacts,
    // 关系信息
    List<RelationshipInfo> relationships,
    // 能力列表（从境界获取）
    List<String> abilities,
    // 综合战力评估
    PowerAssessment powerAssessment
) {
    /**
     * 数值属性值
     */
    public record StatValue(
        Long attributeId,
        String attributeName,
        String displayUnit,
        BigDecimal currentValue,
        BigDecimal maxValue,
        BigDecimal baseValue,
        String growthFormula,
        Double progressPercentage
    ) {
        public static StatValue fromEntity(CharacterStat stat) {
            var attr = stat.getAttribute();
            BigDecimal max = attr.getMaxValue() != null ? attr.getMaxValue() : BigDecimal.valueOf(999999);
            double progress = max.compareTo(BigDecimal.ZERO) > 0
                ? stat.getCurrentValue().divide(max, 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100
                : 0.0;

            return new StatValue(
                attr.getId(),
                attr.getName(),
                attr.getDisplayUnit(),
                stat.getCurrentValue(),
                max,
                attr.getBaseValue(),
                attr.getGrowthFormula(),
                progress
            );
        }
    }

    /**
     * 修炼信息
     */
    public record CultivationInfo(
        Long cultivationSystemId,
        String cultivationSystemName,
        Long currentRealmId,
        String currentRealmName,
        Integer realmOrder,
        Integer realmProgress,
        String realmDescription,
        String realmRequirements,
        Integer breakthroughAttempts,
        String nextRealmName,
        Integer nextRealmOrder
    ) {
        public static CultivationInfo fromEntity(CharacterCultivation cultivation,
                CultivationRealm nextRealm) {
            if (cultivation == null) return null;

            var system = cultivation.getCultivationSystem();
            var realm = cultivation.getCurrentRealm();

            return new CultivationInfo(
                system.getId(),
                system.getName(),
                realm != null ? realm.getId() : null,
                realm != null ? realm.getRealmName() : "未入门",
                realm != null ? realm.getRealmOrder() : 0,
                cultivation.getRealmProgress(),
                realm != null ? realm.getDescription() : null,
                realm != null ? realm.getRequirements() : null,
                cultivation.getBreakthroughAttempts(),
                nextRealm != null ? nextRealm.getRealmName() : null,
                nextRealm != null ? nextRealm.getRealmOrder() : null
            );
        }
    }

    /**
     * 法宝信息
     */
    public record ArtifactInfo(
        Long artifactId,
        String artifactName,
        String grade,
        String artifactType,
        String effects,
        String requirements,
        Long artifactSystemId,
        String artifactSystemName,
        Boolean meetsRequirements
    ) {
        public static ArtifactInfo fromEntity(Artifact artifact, Boolean meetsRequirements) {
            var system = artifact.getArtifactSystem();

            return new ArtifactInfo(
                artifact.getId(),
                artifact.getName(),
                artifact.getGrade(),
                artifact.getArtifactType(),
                artifact.getEffects(),
                artifact.getRequirements(),
                system != null ? system.getId() : null,
                system != null ? system.getName() : null,
                meetsRequirements
            );
        }
    }

    /**
     * 关系信息
     */
    public record RelationshipInfo(
        Long relationshipId,
        Long relatedCharacterId,
        String relatedCharacterName,
        String relationshipType,
        String description
    ) {}

    /**
     * 战力评估
     */
    public record PowerAssessment(
        BigDecimal overallPower,
        String powerLevel,
        String assessment,
        List<String> strengths,
        List<String> weaknesses
    ) {}

    /**
     * 从实体构建完整面板
     */
    public static CharacterAttributePanelResponse fromEntity(
            Character character,
            List<CharacterStat> stats,
            CharacterCultivation cultivation,
            CultivationRealm nextRealm,
            List<Artifact> artifacts,
            List<String> abilities,
            PowerAssessment powerAssessment) {

        List<StatValue> statValues = stats.stream()
            .map(StatValue::fromEntity)
            .toList();

        CultivationInfo cultivationInfo = CultivationInfo.fromEntity(cultivation, nextRealm);

        List<ArtifactInfo> artifactInfos = artifacts.stream()
            .map(a -> ArtifactInfo.fromEntity(a, null)) // requirements check done separately
            .toList();

        return new CharacterAttributePanelResponse(
            character.getId(),
            character.getNovel().getId(),
            character.getName(),
            character.getAge(),
            character.getGender() != null ? character.getGender().name() : "UNKNOWN",
            character.getIdentity(),
            character.getPersonality(),
            character.getAppearance(),
            character.getBackground(),
            character.getAvatar(),
            character.getCreatedAt(),
            character.getUpdatedAt(),
            statValues,
            cultivationInfo,
            artifactInfos,
            List.of(), // relationships fetched separately if needed
            abilities,
            powerAssessment
        );
    }
}
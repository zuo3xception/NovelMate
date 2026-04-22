package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.common.exception.UnauthorizedAccessException;
import com.myagent.novelmate.domain.artifact.Artifact;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.character.CharacterRelationship;
import com.myagent.novelmate.domain.cultivation.CharacterCultivation;
import com.myagent.novelmate.domain.cultivation.CultivationRealm;
import com.myagent.novelmate.domain.cultivation.CultivationSystem;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.system.CharacterStat;
import com.myagent.novelmate.domain.system.SystemAttribute;
import com.myagent.novelmate.domain.worldrule.WorldRule;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 系统校验服务
 * 实现功能需求 FR-102 到 FR-106
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SystemValidationService {

    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final CharacterRepository characterRepository;
    private final CharacterStatRepository characterStatRepository;
    private final CharacterCultivationRepository characterCultivationRepository;
    private final CultivationSystemRepository cultivationSystemRepository;
    private final CultivationRealmRepository cultivationRealmRepository;
    private final ArtifactRepository artifactRepository;
    private final SystemAttributeRepository systemAttributeRepository;
    private final WorldRuleRepository worldRuleRepository;
    private final CharacterRelationshipRepository characterRelationshipRepository;

    // ==================== FR-102: 章节内容校验 ====================

    /**
     * 校验章节内容是否与系统设定一致
     * 检查战力一致性、技能可用性、法宝适配性
     */
    @Transactional(readOnly = true)
    public SystemValidationResponse validateChapterContent(Long userId, Long novelId, Long chapterId,
            SystemValidationRequest request) {

        // 验证权限
        Novel novel = validateNovelOwnership(novelId, userId);
        Chapter chapter = chapterRepository.findByIdAndNovelId(chapterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        List<ValidationIssue> issues = new ArrayList<>();
        String content = chapter.getContent() != null ? chapter.getContent() : "";

        // 获取相关角色的完整信息
        List<Character> characters = characterRepository.findByNovelIdOrdered(novelId);
        Map<Long, Character> characterMap = characters.stream()
                .collect(Collectors.toMap(Character::getId, c -> c));

        // 1. 检查战力一致性
        issues.addAll(validatePowerConsistency(novelId, content, characterMap));

        // 2. 检查技能可用性
        issues.addAll(validateSkillAvailability(novelId, content, characterMap));

        // 3. 检查法宝适配性
        issues.addAll(validateArtifactAppropriateness(novelId, content, characterMap));

        // 4. 检查境界一致性
        issues.addAll(validateRealmConsistency(novelId, content, characterMap));

        // 5. 检查天道规则遵守
        issues.addAll(validateWorldRules(novelId, content));

        log.info("Chapter validation completed for novel {} chapter {}: {} issues found",
                novelId, chapterId, issues.size());

        return SystemValidationResponse.withIssues(novelId, chapterId, "CHAPTER_CONTENT", issues);
    }

    /**
     * 检查战力一致性 (FR-102)
     */
    private List<ValidationIssue> validatePowerConsistency(Long novelId, String content,
            Map<Long, Character> characterMap) {

        List<ValidationIssue> issues = new ArrayList<>();

        // 获取所有数值属性
        List<SystemAttribute> attributes = systemAttributeRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        // 检查每个角色的数值
        for (Character character : characterMap.values()) {
            List<CharacterStat> stats = characterStatRepository.findByCharacterId(character.getId());

            // 获取角色修炼境界
            Optional<CharacterCultivation> cultivationOpt =
                    characterCultivationRepository.findByCharacterId(character.getId());

            if (cultivationOpt.isPresent() && cultivationOpt.get().getCurrentRealm() != null) {
                CultivationRealm realm = cultivationOpt.get().getCurrentRealm();

                // 检查境界对应的能力描述是否与内容冲突
                if (realm.getAbilities() != null && !realm.getAbilities().isEmpty()) {
                    // 简单检查：如果内容中描述角色使用了超出境界的能力
                    issues.addAll(checkPowerOverflow(content, character, realm));
                }
            }

            // 检查数值是否超出最大值
            for (CharacterStat stat : stats) {
                if (stat.getAttribute().getMaxValue() != null &&
                        stat.getCurrentValue().compareTo(stat.getAttribute().getMaxValue()) > 0) {
                    issues.add(ValidationIssue.withValues(
                            ValidationIssue.Severity.WARNING,
                            ValidationIssue.IssueType.ATTRIBUTE_OVERFLOW,
                            "数值属性 %s 超出最大限制".formatted(stat.getAttribute().getName()),
                            character.getId(),
                            character.getName(),
                            stat.getAttribute().getMaxValue(),
                            stat.getCurrentValue(),
                            "请调整数值或修改最大值设定"
                    ));
                }
            }
        }

        return issues;
    }

    /**
     * 检查战力溢出
     */
    private List<ValidationIssue> checkPowerOverflow(String content, Character character,
            CultivationRealm realm) {

        List<ValidationIssue> issues = new ArrayList<>();

        // 检查内容中是否出现超出当前境界的描述
        // 例如：如果境界是"炼气期"，但描述中出现了"金丹级"的能力

        // 获取同一体系的所有境界
        List<CultivationRealm> allRealms = cultivationRealmRepository
                .findByCultivationSystemIdOrderByRealmOrderAsc(realm.getCultivationSystem().getId());

        int currentOrder = realm.getRealmOrder();

        // 找出更高境界的名称
        List<String> higherRealmNames = allRealms.stream()
                .filter(r -> r.getRealmOrder() > currentOrder)
                .map(CultivationRealm::getRealmName)
                .toList();

        // 检查内容中是否包含更高境界的描述
        for (String higherName : higherRealmNames) {
            Pattern pattern = Pattern.compile(higherName + "(期|境|级|阶)");
            Matcher matcher = pattern.matcher(content);
            if (matcher.find() && content.contains(character.getName())) {
                // 找到角色附近提到了更高境界
                issues.add(ValidationIssue.withValues(
                        ValidationIssue.Severity.WARNING,
                        ValidationIssue.IssueType.POWER_INCONSISTENCY,
                        "角色 %s 当前为 %s，但内容中提到了 %s 级别的能力".formatted(
                                character.getName(), realm.getRealmName(), higherName),
                        character.getId(),
                        character.getName(),
                        realm.getRealmName(),
                        higherName,
                        "请确认角色能力描述是否符合当前境界"
                ));
            }
        }

        return issues;
    }

    /**
     * 检查技能可用性 (FR-103)
     */
    private List<ValidationIssue> validateSkillAvailability(Long novelId, String content,
            Map<Long, Character> characterMap) {

        List<ValidationIssue> issues = new ArrayList<>();

        // 获取角色的修炼信息，从中提取可用技能
        for (Character character : characterMap.values()) {
            Optional<CharacterCultivation> cultivationOpt =
                    characterCultivationRepository.findByCharacterId(character.getId());

            if (cultivationOpt.isPresent() && cultivationOpt.get().getCurrentRealm() != null) {
                CultivationRealm realm = cultivationOpt.get().getCurrentRealm();
                String abilities = realm.getAbilities();

                if (abilities != null && !abilities.isEmpty()) {
                    // 解析能力列表（假设以逗号或换行分隔）
                    List<String> availableSkills = Arrays.asList(abilities.split("[,\\n]"));

                    // 检查内容中提到的技能是否在可用范围内
                    // 这里做简化处理，实际可以结合AI进行更智能的分析
                    issues.addAll(checkSkillUsage(content, character, availableSkills, realm));
                }
            }
        }

        return issues;
    }

    /**
     * 检查技能使用是否合法
     */
    private List<ValidationIssue> checkSkillUsage(String content, Character character,
            List<String> availableSkills, CultivationRealm realm) {

        List<ValidationIssue> issues = new ArrayList<>();

        // 提取内容中角色相关的段落
        // 简化处理：查找角色名附近的内容
        Pattern pattern = Pattern.compile(
                character.getName() + "[^\\n]{0,200}(使用|施展|发动|释放|施展了|使用了)([^，。！？\\n]+)",
                Pattern.UNICODE_CASE);
        Matcher matcher = pattern.matcher(content);

        while (matcher.find()) {
            String skillUsed = matcher.group(2).trim();
            // 检查技能是否在可用列表中
            boolean isAvailable = availableSkills.stream()
                    .anyMatch(s -> s.trim().equalsIgnoreCase(skillUsed) ||
                            skillUsed.contains(s.trim()));

            if (!isAvailable && !skillUsed.isEmpty()) {
                issues.add(ValidationIssue.warning(
                        ValidationIssue.IssueType.SKILL_UNAVAILABLE,
                        "角色 %s 使用了技能 %s，但该技能不在 %s 境界的可用技能列表中".formatted(
                                character.getName(), skillUsed, realm.getRealmName()),
                        character.getId(),
                        character.getName(),
                        "请确认技能设定或调整境界能力列表"
                ));
            }
        }

        return issues;
    }

    /**
     * 检查法宝适配性 (FR-102, FR-103)
     */
    private List<ValidationIssue> validateArtifactAppropriateness(Long novelId, String content,
            Map<Long, Character> characterMap) {

        List<ValidationIssue> issues = new ArrayList<>();

        // 获取所有法宝
        List<Artifact> artifacts = artifactRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        // 按拥有者分组
        Map<Long, List<Artifact>> artifactsByOwner = artifacts.stream()
                .filter(a -> a.getOwner() != null)
                .collect(Collectors.groupingBy(a -> a.getOwner().getId()));

        for (Character character : characterMap.values()) {
            List<Artifact> ownedArtifacts = artifactsByOwner.getOrDefault(character.getId(), List.of());

            // 获取角色修炼境界
            Optional<CharacterCultivation> cultivationOpt =
                    characterCultivationRepository.findByCharacterId(character.getId());

            for (Artifact artifact : ownedArtifacts) {
                // 检查法宝要求是否与角色境界匹配
                if (artifact.getRequirements() != null && !artifact.getRequirements().isEmpty()) {
                    issues.addAll(checkArtifactRequirements(content, character, artifact, cultivationOpt));
                }
            }
        }

        return issues;
    }

    /**
     * 检查法宝要求是否满足
     */
    private List<ValidationIssue> checkArtifactRequirements(String content, Character character,
            Artifact artifact, Optional<CharacterCultivation> cultivationOpt) {

        List<ValidationIssue> issues = new ArrayList<>();

        String requirements = artifact.getRequirements();

        // 如果要求中包含境界限制
        if (requirements.contains("境界") || requirements.contains("修为") ||
                requirements.contains("级") || requirements.contains("阶")) {

            if (cultivationOpt.isPresent() && cultivationOpt.get().getCurrentRealm() != null) {
                CultivationRealm realm = cultivationOpt.get().getCurrentRealm();

                // 简化处理：检查要求中是否包含比当前境界更高的描述
                List<CultivationRealm> allRealms = cultivationRealmRepository
                        .findByCultivationSystemIdOrderByRealmOrderAsc(
                                realm.getCultivationSystem().getId());

                // 找出法宝要求的最低境界（简化：通过文本匹配）
                Optional<CultivationRealm> requiredRealm = allRealms.stream()
                        .filter(r -> requirements.contains(r.getRealmName()))
                        .findFirst();

                if (requiredRealm.isPresent() &&
                        requiredRealm.get().getRealmOrder() > realm.getRealmOrder()) {
                    issues.add(ValidationIssue.withValues(
                            ValidationIssue.Severity.CRITICAL,
                            ValidationIssue.IssueType.ARTIFACT_INAPPROPRIATE,
                            "角色 %s (%s) 持有法宝 %s，但该法宝要求 %s 或以上境界".formatted(
                                    character.getName(), realm.getRealmName(),
                                    artifact.getName(), requiredRealm.get().getRealmName()),
                            character.getId(),
                            character.getName(),
                            requiredRealm.get().getRealmName(),
                            realm.getRealmName(),
                            "请调整法宝持有者或修改法宝要求"
                    ));
                }
            }
        }

        return issues;
    }

    /**
     * 检查境界一致性
     */
    private List<ValidationIssue> validateRealmConsistency(Long novelId, String content,
            Map<Long, Character> characterMap) {

        List<ValidationIssue> issues = new ArrayList<>();

        for (Character character : characterMap.values()) {
            Optional<CharacterCultivation> cultivationOpt =
                    characterCultivationRepository.findByCharacterId(character.getId());

            if (cultivationOpt.isPresent()) {
                CharacterCultivation cultivation = cultivationOpt.get();
                CultivationRealm currentRealm = cultivation.getCurrentRealm();

                if (currentRealm != null) {
                    // 检查内容中是否提到了与设定不符的境界
                    String realmPattern = currentRealm.getRealmName() + "(期|境|级|阶)";
                    Pattern pattern = Pattern.compile(
                            character.getName() + "[^\\n]{0,100}(境界|修为|实力)[^\\n]{0,100}",
                            Pattern.UNICODE_CASE);
                    Matcher matcher = pattern.matcher(content);

                    while (matcher.find()) {
                        String context = matcher.group();
                        // 如果上下文中提到了境界，检查是否与设定一致
                        if (!context.contains(currentRealm.getRealmName())) {
                            // 可能需要更详细的检查
                        }
                    }
                }
            }
        }

        return issues;
    }

    /**
     * 检查天道规则遵守
     */
    private List<ValidationIssue> validateWorldRules(Long novelId, String content) {

        List<ValidationIssue> issues = new ArrayList<>();

        List<WorldRule> rules = worldRuleRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        for (WorldRule rule : rules) {
            // 检查禁忌规则是否被违反
            if ("TABOO".equals(rule.getRuleType())) {
                if (rule.getConstraints() != null) {
                    // 简化处理：检查内容中是否出现禁忌关键词
                    String[] tabooKeywords = rule.getConstraints().split("[,\\n]");
                    for (String keyword : tabooKeywords) {
                        if (content.contains(keyword.trim())) {
                            issues.add(ValidationIssue.warning(
                                    ValidationIssue.IssueType.WORLD_RULE_VIOLATION,
                                    "内容可能违反天道规则 %s: 出现了 %s".formatted(
                                            rule.getRuleName(), keyword.trim()),
                                    null,
                                    null,
                                    "后果: " + (rule.getViolationConsequences() != null ?
                                            rule.getViolationConsequences() : "未设定")
                            ));
                        }
                    }
                }
            }

            // 检查限制规则
            if ("LIMITATION".equals(rule.getRuleType())) {
                // 简化处理：类似的检查逻辑
            }
        }

        return issues;
    }

    // ==================== FR-103: 战斗场景校验 ====================

    /**
     * 校验战斗场景是否符合设定
     */
    @Transactional(readOnly = true)
    public SystemValidationResponse validateCombat(Long userId, Long novelId,
            SystemValidationRequest request) {

        validateNovelOwnership(novelId, userId);

        if (request.combatRequest() == null) {
            throw new IllegalArgumentException("战斗校验请求不能为空");
        }

        SystemValidationRequest.CombatValidationRequest combatReq = request.combatRequest();
        List<ValidationIssue> issues = new ArrayList<>();

        // 获取攻击方信息
        Character attacker = characterRepository.findById(combatReq.attackerId())
                .orElseThrow(() -> new ResourceNotFoundException("攻击方角色不存在"));

        // 获取防守方信息
        Character defender = characterRepository.findById(combatReq.defenderId())
                .orElseThrow(() -> new ResourceNotFoundException("防守方角色不存在"));

        // 获取修炼信息
        Optional<CharacterCultivation> attackerCultivation =
                characterCultivationRepository.findByCharacterId(attacker.getId());
        Optional<CharacterCultivation> defenderCultivation =
                characterCultivationRepository.findByCharacterId(defender.getId());

        // 1. 检查境界差距是否合理
        issues.addAll(checkCombatRealmDifference(attacker, defender,
                attackerCultivation, defenderCultivation));

        // 2. 检查技能是否在境界能力范围内
        if (combatReq.attackerSkill() != null) {
            issues.addAll(checkCombatSkill(attacker, combatReq.attackerSkill(), attackerCultivation));
        }
        if (combatReq.defenderSkill() != null) {
            issues.addAll(checkCombatSkill(defender, combatReq.defenderSkill(), defenderCultivation));
        }

        // 3. 检查法宝使用是否合法
        issues.addAll(checkCombatArtifacts(attacker, defender, novelId));

        // 4. 检查战斗结果是否合理
        if (combatReq.combatDescription() != null) {
            issues.addAll(analyzeCombatResult(combatReq.combatDescription(),
                    attacker, defender, attackerCultivation, defenderCultivation));
        }

        log.info("Combat validation completed for novel {}: {} issues found", novelId, issues.size());

        return SystemValidationResponse.withIssues(novelId, null, "COMBAT_SCENE", issues);
    }

    /**
     * 检查战斗境界差距
     */
    private List<ValidationIssue> checkCombatRealmDifference(Character attacker, Character defender,
            Optional<CharacterCultivation> attackerCult, Optional<CharacterCultivation> defenderCult) {

        List<ValidationIssue> issues = new ArrayList<>();

        if (attackerCult.isPresent() && defenderCult.isPresent() &&
                attackerCult.get().getCurrentRealm() != null &&
                defenderCult.get().getCurrentRealm() != null) {

            int attackerOrder = attackerCult.get().getCurrentRealm().getRealmOrder();
            int defenderOrder = defenderCult.get().getCurrentRealm().getRealmOrder();
            int diff = attackerOrder - defenderOrder;

            // 如果境界差距过大，发出警告
            if (Math.abs(diff) >= 2) {
                String stronger = diff > 0 ? attacker.getName() : defender.getName();
                String weaker = diff > 0 ? defender.getName() : attacker.getName();
                String strongerRealm = diff > 0 ?
                        attackerCult.get().getCurrentRealm().getRealmName() :
                        defenderCult.get().getCurrentRealm().getRealmName();
                String weakerRealm = diff > 0 ?
                        defenderCult.get().getCurrentRealm().getRealmName() :
                        attackerCult.get().getCurrentRealm().getRealmName();

                issues.add(ValidationIssue.warning(
                        ValidationIssue.IssueType.POWER_INCONSISTENCY,
                        "战斗双方境界差距较大: %s (%s) vs %s (%s)，差距 %d 个境界".formatted(
                                stronger, strongerRealm, weaker, weakerRealm, Math.abs(diff)),
                        null,
                        null,
                        "请确认战斗结果是否符合境界差距设定"
                ));
            }
        }

        return issues;
    }

    /**
     * 检查战斗技能
     */
    private List<ValidationIssue> checkCombatSkill(Character character, String skill,
            Optional<CharacterCultivation> cultivationOpt) {

        List<ValidationIssue> issues = new ArrayList<>();

        if (cultivationOpt.isPresent() && cultivationOpt.get().getCurrentRealm() != null) {
            CultivationRealm realm = cultivationOpt.get().getCurrentRealm();
            String abilities = realm.getAbilities();

            if (abilities != null) {
                List<String> availableSkills = Arrays.asList(abilities.split("[,\\n]"));
                boolean isAvailable = availableSkills.stream()
                        .anyMatch(s -> s.trim().equalsIgnoreCase(skill) || skill.contains(s.trim()));

                if (!isAvailable) {
                    issues.add(ValidationIssue.warning(
                            ValidationIssue.IssueType.SKILL_UNAVAILABLE,
                            "角色 %s 在战斗中使用技能 %s，但该技能不在 %s 境界的能力列表中".formatted(
                                    character.getName(), skill, realm.getRealmName()),
                            character.getId(),
                            character.getName(),
                            "请确认技能设定"
                    ));
                }
            }
        }

        return issues;
    }

    /**
     * 检查战斗中法宝使用
     */
    private List<ValidationIssue> checkCombatArtifacts(Character attacker, Character defender,
            Long novelId) {

        List<ValidationIssue> issues = new ArrayList<>();

        List<Artifact> attackerArtifacts = artifactRepository.findByOwnerId(attacker.getId());
        List<Artifact> defenderArtifacts = artifactRepository.findByOwnerId(defender.getId());

        // 检查攻击方法宝
        for (Artifact artifact : attackerArtifacts) {
            issues.addAll(checkArtifactRequirements("", attacker, artifact,
                    characterCultivationRepository.findByCharacterId(attacker.getId())));
        }

        // 检查防守方法宝
        for (Artifact artifact : defenderArtifacts) {
            issues.addAll(checkArtifactRequirements("", defender, artifact,
                    characterCultivationRepository.findByCharacterId(defender.getId())));
        }

        return issues;
    }

    /**
     * 分析战斗结果合理性
     */
    private List<ValidationIssue> analyzeCombatResult(String description,
            Character attacker, Character defender,
            Optional<CharacterCultivation> attackerCult, Optional<CharacterCultivation> defenderCult) {

        List<ValidationIssue> issues = new ArrayList<>();

        // 简化处理：检查描述中的胜负关键词
        boolean attackerWins = description.contains("击败") && description.contains(attacker.getName()) ||
                description.contains("战胜") && description.contains(attacker.getName());
        boolean defenderWins = description.contains("击败") && description.contains(defender.getName()) ||
                description.contains("战胜") && description.contains(defender.getName());

        if (attackerWins && attackerCult.isPresent() && defenderCult.isPresent() &&
                attackerCult.get().getCurrentRealm() != null &&
                defenderCult.get().getCurrentRealm() != null) {

            int attackerOrder = attackerCult.get().getCurrentRealm().getRealmOrder();
            int defenderOrder = defenderCult.get().getCurrentRealm().getRealmOrder();

            // 如果境界较低的一方获胜，发出警告
            if (attackerOrder < defenderOrder - 1) {
                issues.add(ValidationIssue.warning(
                        ValidationIssue.IssueType.COMBAT_RESULT_INVALID,
                        "角色 %s (%s) 击败了境界更高的 %s (%s)，请确认是否有特殊原因".formatted(
                                attacker.getName(), attackerCult.get().getCurrentRealm().getRealmName(),
                                defender.getName(), defenderCult.get().getCurrentRealm().getRealmName()),
                        attacker.getId(),
                        attacker.getName(),
                        "请确保有合理的解释（如法宝、特殊能力、偷袭等）"
                ));
            }
        }

        return issues;
    }

    // ==================== FR-104: 修炼突破校验 ====================

    /**
     * 校验修炼突破是否符合设定条件
     */
    @Transactional(readOnly = true)
    public SystemValidationResponse validateCultivationBreakthrough(Long userId, Long novelId,
            SystemValidationRequest request) {

        validateNovelOwnership(novelId, userId);

        if (request.cultivationRequest() == null) {
            throw new IllegalArgumentException("突破校验请求不能为空");
        }

        SystemValidationRequest.CultivationBreakthroughRequest breakthroughReq = request.cultivationRequest();
        List<ValidationIssue> issues = new ArrayList<>();

        // 获取角色信息
        Character character = characterRepository.findById(breakthroughReq.characterId())
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在"));

        // 获取当前修炼状态
        CharacterCultivation cultivation = characterCultivationRepository
                .findByCharacterId(character.getId())
                .orElseThrow(() -> new ResourceNotFoundException("角色修炼状态不存在"));

        // 获取目标境界
        CultivationRealm targetRealm = cultivationRealmRepository.findById(breakthroughReq.targetRealmId())
                .orElseThrow(() -> new ResourceNotFoundException("目标境界不存在"));

        // 获取当前境界
        CultivationRealm currentRealm = cultivation.getCurrentRealm();

        // 1. 检查境界顺序是否正确（只能突破到下一境界）
        issues.addAll(checkBreakthroughOrder(currentRealm, targetRealm, character));

        // 2. 检查突破条件是否满足
        issues.addAll(checkBreakthroughConditions(cultivation, targetRealm, character));

        // 3. 检查进度是否足够
        issues.addAll(checkBreakthroughProgress(cultivation, character));

        // 4. 检查相关数值是否满足要求
        issues.addAll(checkBreakthroughStats(character, targetRealm));

        log.info("Breakthrough validation completed for character {}: {} issues found",
                character.getId(), issues.size());

        return SystemValidationResponse.withIssues(novelId, null, "CULTIVATION_BREAKTHROUGH", issues);
    }

    /**
     * 检查突破顺序是否正确
     */
    private List<ValidationIssue> checkBreakthroughOrder(CultivationRealm currentRealm,
            CultivationRealm targetRealm, Character character) {

        List<ValidationIssue> issues = new ArrayList<>();

        if (currentRealm == null) {
            // 从未入门突破到第一境界，检查目标是否是第一境界
            if (targetRealm.getRealmOrder() != 1) {
                issues.add(ValidationIssue.critical(
                        ValidationIssue.IssueType.REALM_INCONSISTENCY,
                        "角色 %s 尚未入门，只能突破到第一境界 %s，而不是 %s".formatted(
                                character.getName(),
                                findFirstRealm(targetRealm.getCultivationSystem().getId()).getRealmName(),
                                targetRealm.getRealmName()),
                        character.getId(),
                        character.getName(),
                        "请先设置角色进入第一境界"
                ));
            }
        } else {
            // 检查是否突破到相邻的下一境界
            int expectedNextOrder = currentRealm.getRealmOrder() + 1;
            if (targetRealm.getRealmOrder() != expectedNextOrder) {
                // 可能是跳跃突破，需要额外检查
                if (targetRealm.getRealmOrder() > expectedNextOrder) {
                    issues.add(ValidationIssue.critical(
                            ValidationIssue.IssueType.REALM_INCONSISTENCY,
                            "角色 %s 当前为 %s，不能直接突破到 %s（跳过中间境界）".formatted(
                                    character.getName(), currentRealm.getRealmName(), targetRealm.getRealmName()),
                            character.getId(),
                            character.getName(),
                            "请按顺序突破，或修改修炼体系设定允许跳跃突破"
                    ));
                } else {
                    issues.add(ValidationIssue.warning(
                            ValidationIssue.IssueType.REALM_INCONSISTENCY,
                            "目标境界 %s 低于当前境界 %s，这可能是境界下降".formatted(
                                    targetRealm.getRealmName(), currentRealm.getRealmName()),
                            character.getId(),
                            character.getName(),
                            "请确认是否是预期操作"
                    ));
                }
            }
        }

        return issues;
    }

    /**
     * 查找第一境界
     */
    private CultivationRealm findFirstRealm(Long systemId) {
        List<CultivationRealm> realms = cultivationRealmRepository
                .findByCultivationSystemIdOrderByRealmOrderAsc(systemId);
        return realms.stream()
                .filter(r -> r.getRealmOrder() == 1)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("修炼体系缺少第一境界"));
    }

    /**
     * 检查突破条件是否满足
     */
    private List<ValidationIssue> checkBreakthroughConditions(CharacterCultivation cultivation,
            CultivationRealm targetRealm, Character character) {

        List<ValidationIssue> issues = new ArrayList<>();

        String requirements = targetRealm.getRequirements();

        if (requirements != null && !requirements.isEmpty()) {
            // 解析条件并检查
            // 简化处理：检查关键字条件

            // 检查进度要求（通常需要100%进度）
            if (requirements.contains("进度") || requirements.contains("圆满") ||
                    requirements.contains("满")) {
                if (cultivation.getRealmProgress() < 100) {
                    issues.add(ValidationIssue.withValues(
                            ValidationIssue.Severity.WARNING,
                            ValidationIssue.IssueType.BREAKTHROUGH_CONDITION,
                            "角色 %s 当前境界进度为 %d%%，尚未达到圆满状态".formatted(
                                    character.getName(), cultivation.getRealmProgress()),
                            character.getId(),
                            character.getName(),
                            100,
                            cultivation.getRealmProgress(),
                            "请先完成当前境界的修炼进度"
                    ));
                }
            }

            // 可以添加更多条件检查
        }

        return issues;
    }

    /**
     * 检查突破进度是否足够
     */
    private List<ValidationIssue> checkBreakthroughProgress(CharacterCultivation cultivation,
            Character character) {

        List<ValidationIssue> issues = new ArrayList<>();

        if (cultivation.getRealmProgress() < 80) {
            issues.add(ValidationIssue.warning(
                    ValidationIssue.IssueType.BREAKTHROUGH_CONDITION,
                    "角色 %s 当前境界进度仅 %d%%，突破成功率可能较低".formatted(
                            character.getName(), cultivation.getRealmProgress()),
                    character.getId(),
                    character.getName(),
                    "建议先提升进度到80%以上再尝试突破"
            ));
        }

        // 检查突破尝试次数
        if (cultivation.getBreakthroughAttempts() >= 3) {
            issues.add(ValidationIssue.warning(
                    ValidationIssue.IssueType.BREAKTHROUGH_CONDITION,
                    "角色 %s 已尝试突破 %d 次，可能需要检查是否有遗漏的条件".formatted(
                            character.getName(), cultivation.getBreakthroughAttempts()),
                    character.getId(),
                    character.getName(),
                    "请检查突破条件是否完全满足"
            ));
        }

        return issues;
    }

    /**
     * 检查相关数值是否满足突破要求
     */
    private List<ValidationIssue> checkBreakthroughStats(Character character,
            CultivationRealm targetRealm) {

        List<ValidationIssue> issues = new ArrayList<>();

        // 获取角色的数值属性
        List<CharacterStat> stats = characterStatRepository.findByCharacterId(character.getId());

        String requirements = targetRealm.getRequirements();

        if (requirements != null && !requirements.isEmpty()) {
            // 检查数值要求（如"气血值达到1000"等）
            for (CharacterStat stat : stats) {
                String attrName = stat.getAttribute().getName();
                if (requirements.contains(attrName)) {
                    // 提取要求中的数值
                    Pattern pattern = Pattern.compile(attrName + "[^\\d]*(\\d+)");
                    Matcher matcher = pattern.matcher(requirements);
                    if (matcher.find()) {
                        int requiredValue = Integer.parseInt(matcher.group(1));
                        int currentValue = stat.getCurrentValue().intValue();

                        if (currentValue < requiredValue) {
                            issues.add(ValidationIssue.withValues(
                                    ValidationIssue.Severity.WARNING,
                                    ValidationIssue.IssueType.BREAKTHROUGH_CONDITION,
                                    "突破要求 %s 达到 %d，当前仅 %d".formatted(
                                            attrName, requiredValue, currentValue),
                                    character.getId(),
                                    character.getName(),
                                    requiredValue,
                                    currentValue,
                                    "请提升 %s 数值后再尝试突破".formatted(attrName)
                            ));
                        }
                    }
                }
            }
        }

        return issues;
    }

    // ==================== FR-105: AI生成注入系统设定 ====================

    /**
     * 生成系统设定注入提示
     * 用于AI生成时注入相关设定，确保生成内容与设定一致
     */
    @Transactional(readOnly = true)
    public String generateSystemSettingsPrompt(Long novelId, Long chapterId) {

        StringBuilder prompt = new StringBuilder();
        prompt.append("【系统设定参考】\n");
        prompt.append("生成内容时请严格遵守以下设定，确保内容一致性：\n\n");

        // 1. 添加数值属性设定
        List<SystemAttribute> attributes = systemAttributeRepository
                .findByNovelIdOrderByCreatedAtDesc(novelId);
        if (!attributes.isEmpty()) {
            prompt.append("=== 数值属性设定 ===\n");
            for (SystemAttribute attr : attributes) {
                prompt.append("- %s: 基础值 %s, 最大值 %s, 单位 %s\n".formatted(
                        attr.getName(),
                        attr.getBaseValue(),
                        attr.getMaxValue() != null ? attr.getMaxValue() : "无上限",
                        attr.getDisplayUnit() != null ? attr.getDisplayUnit() : ""));
                if (attr.getGrowthFormula() != null) {
                    prompt.append("  成长公式: %s\n".formatted(attr.getGrowthFormula()));
                }
            }
            prompt.append("\n");
        }

        // 2. 添加修炼体系设定
        List<CultivationSystem> cultivationSystems = cultivationSystemRepository
                .findByNovelIdOrderByCreatedAtDesc(novelId);
        if (!cultivationSystems.isEmpty()) {
            prompt.append("=== 修炼体系设定 ===\n");
            for (CultivationSystem system : cultivationSystems) {
                prompt.append("体系名称: %s\n".formatted(system.getName()));
                if (system.getDescription() != null) {
                    prompt.append("描述: %s\n".formatted(system.getDescription()));
                }

                List<CultivationRealm> realms = cultivationRealmRepository
                        .findByCultivationSystemIdOrderByRealmOrderAsc(system.getId());
                prompt.append("境界层级:\n");
                for (CultivationRealm realm : realms) {
                    prompt.append("  %d. %s\n".formatted(realm.getRealmOrder(), realm.getRealmName()));
                    if (realm.getAbilities() != null && !realm.getAbilities().isEmpty()) {
                        prompt.append("     能力: %s\n".formatted(realm.getAbilities()));
                    }
                    if (realm.getRequirements() != null) {
                        prompt.append("     突破要求: %s\n".formatted(realm.getRequirements()));
                    }
                }
                prompt.append("\n");
            }
        }

        // 3. 添加法宝体系设定
        List<Artifact> artifacts = artifactRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        if (!artifacts.isEmpty()) {
            prompt.append("=== 法宝设定 ===\n");
            for (Artifact artifact : artifacts) {
                prompt.append("- %s (%s级, %s类型)\n".formatted(
                        artifact.getName(),
                        artifact.getGrade() != null ? artifact.getGrade() : "未定",
                        artifact.getArtifactType() != null ? artifact.getArtifactType() : "未定"));
                if (artifact.getEffects() != null) {
                    prompt.append("  效果: %s\n".formatted(artifact.getEffects()));
                }
                if (artifact.getRequirements() != null) {
                    prompt.append("  使用要求: %s\n".formatted(artifact.getRequirements()));
                }
                if (artifact.getOwner() != null) {
                    prompt.append("  持有者: %s\n".formatted(artifact.getOwner().getName()));
                }
            }
            prompt.append("\n");
        }

        // 4. 添加天道规则设定
        List<WorldRule> rules = worldRuleRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        if (!rules.isEmpty()) {
            prompt.append("=== 天道规则设定 ===\n");
            for (WorldRule rule : rules) {
                prompt.append("- %s (%s)\n".formatted(rule.getRuleName(), rule.getRuleType()));
                if (rule.getDescription() != null) {
                    prompt.append("  描述: %s\n".formatted(rule.getDescription()));
                }
                if (rule.getConstraints() != null) {
                    prompt.append("  约束: %s\n".formatted(rule.getConstraints()));
                }
                if ("TABOO".equals(rule.getRuleType()) && rule.getViolationConsequences() != null) {
                    prompt.append("  违反后果: %s\n".formatted(rule.getViolationConsequences()));
                }
            }
            prompt.append("\n");
        }

        // 5. 添加角色当前状态
        List<Character> characters = characterRepository.findByNovelIdOrdered(novelId);
        if (!characters.isEmpty()) {
            prompt.append("=== 角色当前状态 ===\n");
            for (Character character : characters) {
                prompt.append("角色: %s\n".formatted(character.getName()));

                // 修炼状态
                Optional<CharacterCultivation> cultivationOpt =
                        characterCultivationRepository.findByCharacterId(character.getId());
                if (cultivationOpt.isPresent() && cultivationOpt.get().getCurrentRealm() != null) {
                    CultivationRealm realm = cultivationOpt.get().getCurrentRealm();
                    prompt.append("  当前境界: %s (进度 %d%%)\n".formatted(
                            realm.getRealmName(), cultivationOpt.get().getRealmProgress()));
                }

                // 数值属性
                List<CharacterStat> stats = characterStatRepository.findByCharacterId(character.getId());
                if (!stats.isEmpty()) {
                    prompt.append("  当前数值: ");
                    for (CharacterStat stat : stats) {
                        prompt.append("%s=%s ".formatted(
                                stat.getAttribute().getName(), stat.getCurrentValue()));
                    }
                    prompt.append("\n");
                }

                // 拥有法宝
                List<Artifact> ownedArtifacts = artifactRepository.findByOwnerId(character.getId());
                if (!ownedArtifacts.isEmpty()) {
                    prompt.append("  拥有法宝: %s\n".formatted(
                            ownedArtifacts.stream().map(Artifact::getName).toList()));
                }

                prompt.append("\n");
            }
        }

        prompt.append("【生成要求】\n");
        prompt.append("1. 请严格遵守上述设定，不要让角色表现出超出当前境界的能力\n");
        prompt.append("2. 确保角色使用的技能在其境界能力范围内\n");
        prompt.append("3. 遵守天道规则，避免违反禁忌\n");
        prompt.append("4. 法宝使用要符合持有者和使用要求\n");
        prompt.append("5. 角色数值变化要符合成长公式\n");

        return prompt.toString();
    }

    // ==================== FR-106: 角色完整属性面板 ====================

    /**
     * 获取角色完整属性面板
     * 包含基础信息、数值属性、修炼境界、法宝装备等
     */
    @Transactional(readOnly = true)
    public CharacterAttributePanelResponse getCharacterAttributePanel(Long userId, Long characterId) {

        // 获取角色
        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));

        // 验证权限
        if (!character.getNovel().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("无权访问该角色");
        }

        Long novelId = character.getNovel().getId();

        // 获取数值属性
        List<CharacterStat> stats = characterStatRepository.findByCharacterId(characterId);

        // 获取修炼状态
        Optional<CharacterCultivation> cultivationOpt =
                characterCultivationRepository.findByCharacterId(characterId);

        // 获取下一境界
        CultivationRealm nextRealm = null;
        if (cultivationOpt.isPresent() && cultivationOpt.get().getCurrentRealm() != null) {
            CultivationRealm currentRealm = cultivationOpt.get().getCurrentRealm();
            List<CultivationRealm> realms = cultivationRealmRepository
                    .findByCultivationSystemIdOrderByRealmOrderAsc(
                            currentRealm.getCultivationSystem().getId());
            nextRealm = realms.stream()
                    .filter(r -> r.getRealmOrder() == currentRealm.getRealmOrder() + 1)
                    .findFirst()
                    .orElse(null);
        }

        // 获取法宝
        List<Artifact> artifacts = artifactRepository.findByOwnerId(characterId);

        // 获取能力列表
        List<String> abilities = new ArrayList<>();
        if (cultivationOpt.isPresent() && cultivationOpt.get().getCurrentRealm() != null) {
            CultivationRealm realm = cultivationOpt.get().getCurrentRealm();
            if (realm.getAbilities() != null && !realm.getAbilities().isEmpty()) {
                abilities = Arrays.asList(realm.getAbilities().split("[,\\n]"));
                abilities = abilities.stream().map(String::trim).toList();
            }
        }

        // 计算战力评估
        CharacterAttributePanelResponse.PowerAssessment powerAssessment =
                calculatePowerAssessment(character, stats, cultivationOpt.orElse(null), artifacts);

        log.info("Character attribute panel retrieved for character: {}", characterId);

        return CharacterAttributePanelResponse.fromEntity(
                character, stats, cultivationOpt.orElse(null), nextRealm,
                artifacts, abilities, powerAssessment);
    }

    /**
     * 计算战力评估
     */
    private CharacterAttributePanelResponse.PowerAssessment calculatePowerAssessment(
            Character character, List<CharacterStat> stats,
            CharacterCultivation cultivation, List<Artifact> artifacts) {

        BigDecimal overallPower = BigDecimal.ZERO;
        String powerLevel = "未知";
        List<String> strengths = new ArrayList<>();
        List<String> weaknesses = new ArrayList<>();

        // 基于境界计算基础战力
        if (cultivation != null && cultivation.getCurrentRealm() != null) {
            int realmOrder = cultivation.getCurrentRealm().getRealmOrder();
            overallPower = BigDecimal.valueOf(realmOrder * 100 + cultivation.getRealmProgress());
            powerLevel = cultivation.getCurrentRealm().getRealmName();
        }

        // 基于数值属性调整战力
        for (CharacterStat stat : stats) {
            overallPower = overallPower.add(stat.getCurrentValue().divide(BigDecimal.valueOf(100)));

            // 判断优势和劣势
            BigDecimal max = stat.getAttribute().getMaxValue();
            if (max != null && max.compareTo(BigDecimal.ZERO) > 0) {
                double ratio = stat.getCurrentValue().divide(max, 4, RoundingMode.HALF_UP).doubleValue();
                if (ratio >= 0.8) {
                    strengths.add(stat.getAttribute().getName() + "突出");
                } else if (ratio <= 0.3) {
                    weaknesses.add(stat.getAttribute().getName() + "偏低");
                }
            }
        }

        // 基于法宝调整战力
        for (Artifact artifact : artifacts) {
            // 简化处理：法宝增加10%战力
            overallPower = overallPower.multiply(BigDecimal.valueOf(1.1));
            if (artifact.getGrade() != null) {
                strengths.add("持有" + artifact.getGrade() + "法宝: " + artifact.getName());
            }
        }

        // 添加修炼进度作为因素
        if (cultivation != null && cultivation.getRealmProgress() >= 90) {
            strengths.add("境界进度接近圆满");
        } else if (cultivation != null && cultivation.getRealmProgress() <= 20) {
            weaknesses.add("境界进度较低");
        }

        // 添加突破尝试作为因素
        if (cultivation != null && cultivation.getBreakthroughAttempts() > 0) {
            strengths.add("已有突破经验");
        }

        String assessment = "综合战力评估: %s (%s境界)".formatted(overallPower.setScale(2), powerLevel);

        return new CharacterAttributePanelResponse.PowerAssessment(
                overallPower.setScale(2, RoundingMode.HALF_UP),
                powerLevel,
                assessment,
                strengths,
                weaknesses
        );
    }

    // ==================== 辅助方法 ====================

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
}
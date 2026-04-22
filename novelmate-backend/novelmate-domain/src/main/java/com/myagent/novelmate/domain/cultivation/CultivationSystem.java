package com.myagent.novelmate.domain.cultivation;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 修炼体系定义
 * 用于定义小说世界观中的修炼体系（如修仙体系、魔法体系等）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "cultivation_systems", indexes = {
    @Index(name = "idx_cult_novel_id", columnList = "novel_id")
})
@Comment("修炼体系表 - 定义世界观中的修炼体系")
public class CultivationSystem {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Comment("体系ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 100)
    @Comment("体系名称")
    private String name;

    @Column(columnDefinition = "TEXT")
    @Comment("体系描述")
    private String description;

    @OneToMany(mappedBy = "cultivationSystem", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CultivationRealm> realms = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public void addRealm(CultivationRealm realm) {
        realms.add(realm);
        realm.setCultivationSystem(this);
    }

    public void removeRealm(CultivationRealm realm) {
        realms.remove(realm);
        realm.setCultivationSystem(null);
    }
}
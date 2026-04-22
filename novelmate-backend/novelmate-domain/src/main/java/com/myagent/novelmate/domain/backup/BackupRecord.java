package com.myagent.novelmate.domain.backup;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "backup_records", indexes = {
    @Index(name = "idx_br_user_id", columnList = "user_id")
})
@Comment("备份记录表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BackupRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("记录ID")
    private Long id;

    @Column(name = "user_id", nullable = false)
    @Comment("用户ID")
    private Long userId;

    @Column(name = "file_name", length = 255, nullable = false)
    @Comment("备份文件名")
    private String fileName;

    @Column(name = "file_size")
    @Comment("文件大小（字节）")
    private Long fileSize;

    @Column
    @Comment("是否加密")
    @Builder.Default
    private Boolean encrypted = true;

    @Column(name = "backup_type", length = 20)
    @Comment("备份类型：FULL, PARTIAL")
    @Builder.Default
    private String backupType = "FULL";

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
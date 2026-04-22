package com.myagent.novelmate.domain.analysis;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 导入小说实体
 * 用于记录外部小说文件的导入过程和分析结果
 */
@Entity
@Table(name = "imported_novels", indexes = {
    @Index(name = "idx_import_user_id", columnList = "user_id"),
    @Index(name = "idx_import_status", columnList = "status")
})
@Comment("导入小说表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportedNovel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("导入记录ID")
    private Long id;

    @Column(nullable = false)
    @Comment("用户ID")
    private Long userId;

    @Column(name = "original_file_name", nullable = false, length = 255)
    @Comment("原始文件名")
    private String originalFileName;

    @Column(name = "file_path", nullable = false, length = 500)
    @Comment("文件存储路径")
    private String filePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_format", nullable = false, length = 20)
    @Comment("文件格式：TXT/EPUB/DOCX")
    private FileFormat fileFormat;

    @Column(name = "file_size")
    @Comment("文件大小（字节）")
    private Integer fileSize;

    @Column(name = "novel_title", length = 200)
    @Comment("解析后的小说标题")
    private String novelTitle;

    @Column(name = "author_name", length = 100)
    @Comment("解析后的作者名")
    private String authorName;

    @Column(name = "total_chapters", columnDefinition = "integer default 0")
    @Comment("总章节数")
    @Builder.Default
    private Integer totalChapters = 0;

    @Column(name = "total_words", columnDefinition = "integer default 0")
    @Comment("总字数")
    @Builder.Default
    private Integer totalWords = 0;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(20) default 'PENDING'")
    @Comment("导入状态：PENDING/PROCESSING/COMPLETED/FAILED")
    @Builder.Default
    private ImportStatus status = ImportStatus.PENDING;

    @Column(name = "error_message", columnDefinition = "text")
    @Comment("错误信息")
    private String errorMessage;

    @Column(name = "analysis_result", columnDefinition = "text")
    @Comment("分析结果（JSON格式）")
    private String analysisResult;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_novel_id")
    @Comment("关联的目标小说ID")
    private Novel targetNovel;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "ImportedNovel{" + originalFileName + " (userId=" + userId + ", status=" + status + ")}";
    }
}
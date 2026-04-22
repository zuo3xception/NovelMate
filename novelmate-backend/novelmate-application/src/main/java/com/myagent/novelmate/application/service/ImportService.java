package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.analysis.ImportNovelRequest;
import com.myagent.novelmate.application.dto.request.ChapterCreateRequest;
import com.myagent.novelmate.domain.analysis.FileFormat;
import com.myagent.novelmate.domain.analysis.ImportStatus;
import com.myagent.novelmate.domain.analysis.ImportedNovel;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.novel.NovelStatus;
import com.myagent.novelmate.domain.user.User;
import com.myagent.novelmate.infrastructure.repository.ImportedNovelRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import com.myagent.novelmate.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.UUID;

/**
 * 小说导入服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImportService {

    private final ImportedNovelRepository importedNovelRepository;
    private final NovelRepository novelRepository;
    private final UserRepository userRepository;
    private final ChapterService chapterService;

    private static final String UPLOAD_DIR = "./uploads";

    /**
     * 导入小说文件
     */
    @Transactional
    public ImportedNovel importNovel(Long userId, MultipartFile file, ImportNovelRequest request) throws IOException {
        // 保存文件
        String filePath = saveFile(file);

        // 创建导入记录
        ImportedNovel imported = ImportedNovel.builder()
            .userId(userId)
            .originalFileName(file.getOriginalFilename())
            .filePath(filePath)
            .fileFormat(request.fileFormat())
            .fileSize((int) file.getSize())
            .status(ImportStatus.PENDING)
            .novelTitle(request.novelTitle())
            .build();

        importedNovelRepository.save(imported);

        // 异步处理导入
        processImportAsync(imported.getId());

        return imported;
    }

    /**
     * 保存上传文件
     */
    private String saveFile(MultipartFile file) throws IOException {
        String fileId = UUID.randomUUID().toString();
        String fileName = fileId + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR, fileName);
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, file.getBytes());
        return filePath.toString();
    }

    /**
     * 异步处理导入
     */
    @Async
    @Transactional
    public void processImportAsync(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found: " + importId));

        try {
            imported.setStatus(ImportStatus.PROCESSING);
            importedNovelRepository.save(imported);

            // 根据格式解析文件
            switch (imported.getFileFormat()) {
                case TXT -> parseTxt(imported);
                case EPUB -> parseEpub(imported);
                case DOCX -> parseDocx(imported);
            }

            imported.setStatus(ImportStatus.COMPLETED);
        } catch (Exception e) {
            log.error("Import failed for importId={}: {}", importId, e.getMessage(), e);
            imported.setStatus(ImportStatus.FAILED);
            imported.setErrorMessage(e.getMessage());
        }

        importedNovelRepository.save(imported);
    }

    /**
     * 解析 TXT 文件
     */
    private void parseTxt(ImportedNovel imported) throws IOException {
        String content = Files.readString(Paths.get(imported.getFilePath()), StandardCharsets.UTF_8);

        // 简单章节分割（按"第 X 章"模式）
        Pattern chapterPattern = Pattern.compile("第[\\s]*(零|一|二|三|四|五|六|七|八|九|十|百|千|万|\\d]+)[\\s]*章[\\s]*.*");
        Matcher matcher = chapterPattern.matcher(content);

        // 获取用户
        User user = userRepository.findById(imported.getUserId())
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + imported.getUserId()));

        // 创建目标小说
        Novel novel = Novel.builder()
            .user(user)
            .title(imported.getNovelTitle() != null ? imported.getNovelTitle() : imported.getOriginalFileName())
            .status(NovelStatus.DRAFT)
            .build();
        novelRepository.save(novel);
        imported.setTargetNovel(novel);

        // 分割章节
        int lastEnd = 0;
        int chapterNum = 0;
        java.util.List<String> chapterContents = new java.util.ArrayList<>();
        java.util.List<String> chapterTitles = new java.util.ArrayList<>();

        while (matcher.find()) {
            if (lastEnd > 0) {
                chapterContents.add(content.substring(lastEnd, matcher.start()).trim());
            }
            chapterTitles.add(matcher.group().trim());
            lastEnd = matcher.end();
            chapterNum++;
        }
        // 最后一个章节内容
        if (lastEnd < content.length()) {
            chapterContents.add(content.substring(lastEnd).trim());
        }

        // 如果没有识别到章节格式，整体作为一章
        if (chapterNum == 0) {
            chapterNum = 1;
            chapterTitles.add("第一章");
            chapterContents.add(content);
        }

        // 创建章节
        for (int i = 0; i < chapterContents.size(); i++) {
            String chapterContent = chapterContents.get(i);
            String title = i < chapterTitles.size() ? chapterTitles.get(i) : "第" + (i + 1) + "章";

            chapterService.createChapter(imported.getUserId(), novel.getId(),
                new ChapterCreateRequest(title, chapterContent, "导入章节", null));
        }

        imported.setTotalChapters(chapterNum);
        imported.setTotalWords(content.length());
    }

    /**
     * 解析 EPUB 文件
     */
    private void parseEpub(ImportedNovel imported) {
        // 需要引入 epublib 依赖
        throw new UnsupportedOperationException("EPUB parsing requires epublib dependency. Please add epublib to pom.xml");
    }

    /**
     * 解析 DOCX 文件
     */
    private void parseDocx(ImportedNovel imported) {
        // 需要引入 docx4j 或 poi 依赖
        throw new UnsupportedOperationException("DOCX parsing requires docx4j/poi dependency. Please add docx4j to pom.xml");
    }

    /**
     * 查询导入记录
     */
    public ImportedNovel getImport(Long importId) {
        return importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found: " + importId));
    }

    /**
     * 查询用户的所有导入记录
     */
    public java.util.List<ImportedNovel> listImports(Long userId) {
        return importedNovelRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * 删除导入记录
     */
    @Transactional
    public void deleteImport(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found: " + importId));

        // 删除文件
        try {
            Files.deleteIfExists(Paths.get(imported.getFilePath()));
        } catch (IOException e) {
            log.warn("Failed to delete file: {}", imported.getFilePath());
        }

        importedNovelRepository.delete(imported);
    }
}
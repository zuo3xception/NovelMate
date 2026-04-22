package com.myagent.novelmate.application.service;

import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 导出服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExportService {

    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;

    /**
     * 导出小说为TXT格式
     */
    public byte[] exportToTxt(Long userId, Long novelId) {
        Novel novel = novelRepository.findByIdAndUserId(novelId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             Writer writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8)) {

            // 写入标题和基本信息
            writer.write(novel.getTitle());
            writer.write("\n\n");

            if (novel.getSynopsis() != null && !novel.getSynopsis().isEmpty()) {
                writer.write("简介：\n");
                writer.write(novel.getSynopsis());
                writer.write("\n\n");
            }

            // 写入统计信息
            writer.write("总字数：" + novel.getCurrentWordCount() + "\n");
            writer.write("章节数：" + chapters.size() + "\n");
            writer.write("\n\n");

            // 写入分隔线
            writer.write("========================================\n\n");

            // 写入章节内容
            for (Chapter chapter : chapters) {
                writer.write("第" + chapter.getChapterNumber() + "章 " + chapter.getTitle() + "\n\n");
                if (chapter.getContent() != null) {
                    writer.write(chapter.getContent());
                    writer.write("\n\n");
                }
            }

            writer.flush();
            log.info("Novel {} exported to TXT format by user {}", novelId, userId);
            return baos.toByteArray();

        } catch (IOException e) {
            log.error("Error exporting novel {} to TXT", novelId, e);
            throw new RuntimeException("导出TXT失败", e);
        }
    }

    /**
     * 导出小说为EPUB格式
     * EPUB是一个ZIP文件，包含特定的结构和元数据
     */
    public byte[] exportToEpub(Long userId, Long novelId) {
        Novel novel = novelRepository.findByIdAndUserId(novelId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {

            zos.setLevel(6); // 压缩级别

            // 1. mimetype文件（必须 uncompressed，第一个文件）
            ZipEntry mimetypeEntry = new ZipEntry("mimetype");
            mimetypeEntry.setMethod(ZipEntry.STORED);
            byte[] mimetypeContent = "application/epub+zip".getBytes(StandardCharsets.UTF_8);
            mimetypeEntry.setSize(mimetypeContent.length);
            mimetypeEntry.setCompressedSize(mimetypeContent.length);
            zos.putNextEntry(mimetypeEntry);
            zos.write(mimetypeContent);
            zos.closeEntry();

            // 2. META-INF/container.xml
            zos.putNextEntry(new ZipEntry("META-INF/container.xml"));
            zos.write(createContainerXml());
            zos.closeEntry();

            // 3. OEBPS目录结构
            // 3.1 content.opf（内容清单和元数据）
            zos.putNextEntry(new ZipEntry("OEBPS/content.opf"));
            zos.write(createContentOpf(novel, chapters));
            zos.closeEntry();

            // 3.2 toc.ncx（导航目录）
            zos.putNextEntry(new ZipEntry("OEBPS/toc.ncx"));
            zos.write(createTocNcx(novel, chapters));
            zos.closeEntry();

            // 3.3 样式文件
            zos.putNextEntry(new ZipEntry("OEBPS/styles/style.css"));
            zos.write(createCss());
            zos.closeEntry();

            // 3.4 封面HTML
            zos.putNextEntry(new ZipEntry("OEBPS/cover.xhtml"));
            zos.write(createCoverHtml(novel));
            zos.closeEntry();

            // 3.5 章节HTML文件
            for (Chapter chapter : chapters) {
                String fileName = "OEBPS/chapter_" + chapter.getChapterNumber() + ".xhtml";
                zos.putNextEntry(new ZipEntry(fileName));
                zos.write(createChapterHtml(chapter));
                zos.closeEntry();
            }

            zos.finish();
            log.info("Novel {} exported to EPUB format by user {}", novelId, userId);
            return baos.toByteArray();

        } catch (IOException e) {
            log.error("Error exporting novel {} to EPUB", novelId, e);
            throw new RuntimeException("导出EPUB失败", e);
        }
    }

    private byte[] createContainerXml() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<container version=\"1.0\" xmlns=\"urn:oasis:names:tc:opendocument:xmlns:container\">\n" +
                "  <rootfiles>\n" +
                "    <rootfile full-path=\"OEBPS/content.opf\" media-type=\"application/oebps-package+xml\"/>\n" +
                "  </rootfiles>\n" +
                "</container>\n";
        return xml.getBytes(StandardCharsets.UTF_8);
    }

    private byte[] createContentOpf(Novel novel, List<Chapter> chapters) {
        StringBuilder sb = new StringBuilder();
        String modifiedDate = DateTimeFormatter.ISO_INSTANT.format(Instant.now());

        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<package xmlns=\"http://www.idpf.org/2007/opf\" version=\"3.0\" unique-id=\"bookid\">\n");
        sb.append("  <metadata xmlns:dc=\"http://purl.org/dc/elements/1.1/\">\n");
        sb.append("    <dc:title>").append(escapeXml(novel.getTitle())).append("</dc:title>\n");
        sb.append("    <dc:creator>NovelMate Author</dc:creator>\n");
        sb.append("    <dc:language>zh-CN</dc:language>\n");
        sb.append("    <dc:identifier id=\"bookid\">novelmate-novel-").append(novel.getId()).append("</dc:identifier>\n");
        if (novel.getSynopsis() != null && !novel.getSynopsis().isEmpty()) {
            sb.append("    <dc:description>").append(escapeXml(novel.getSynopsis())).append("</dc:description>\n");
        }
        sb.append("    <meta property=\"dcterms:modified\">").append(modifiedDate).append("</meta>\n");
        sb.append("  </metadata>\n");

        sb.append("  <manifest>\n");
        sb.append("    <item id=\"nav\" href=\"toc.ncx\" media-type=\"application/x-dtbncx+xml\"/>\n");
        sb.append("    <item id=\"cover\" href=\"cover.xhtml\" media-type=\"application/xhtml+xml\"/>\n");
        sb.append("    <item id=\"style\" href=\"styles/style.css\" media-type=\"text/css\"/>\n");

        for (Chapter chapter : chapters) {
            sb.append("    <item id=\"chapter").append(chapter.getChapterNumber())
                    .append("\" href=\"chapter_").append(chapter.getChapterNumber())
                    .append(".xhtml\" media-type=\"application/xhtml+xml\"/>\n");
        }
        sb.append("  </manifest>\n");

        sb.append("  <spine toc=\"nav\">\n");
        sb.append("    <itemref idref=\"cover\"/>\n");
        for (Chapter chapter : chapters) {
            sb.append("    <itemref idref=\"chapter").append(chapter.getChapterNumber()).append("\"/>\n");
        }
        sb.append("  </spine>\n");

        sb.append("</package>\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private byte[] createTocNcx(Novel novel, List<Chapter> chapters) {
        StringBuilder sb = new StringBuilder();

        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<ncx xmlns=\"http://www.daisy.org/z3986/2005/ncx/\" version=\"2005-1\">\n");
        sb.append("  <head>\n");
        sb.append("    <meta name=\"dtb:uid\" content=\"novelmate-novel-").append(novel.getId()).append("\"/>\n");
        sb.append("    <meta name=\"dtb:depth\" content=\"2\"/>\n");
        sb.append("    <meta name=\"dtb:totalPageCount\" content=\"0\"/>\n");
        sb.append("    <meta name=\"dtb:maxPageNumber\" content=\"0\"/>\n");
        sb.append("  </head>\n");
        sb.append("  <docTitle><text>").append(escapeXml(novel.getTitle())).append("</text></docTitle>\n");
        sb.append("  <navMap>\n");

        // 封面
        sb.append("    <navPoint id=\"navpoint-0\" playOrder=\"0\">\n");
        sb.append("      <navLabel><text>封面</text></navLabel>\n");
        sb.append("      <content src=\"cover.xhtml\"/>\n");
        sb.append("    </navPoint>\n");

        // 章节
        int order = 1;
        for (Chapter chapter : chapters) {
            sb.append("    <navPoint id=\"navpoint-").append(order)
                    .append("\" playOrder=\"").append(order).append("\">\n");
            sb.append("      <navLabel><text>第").append(chapter.getChapterNumber())
                    .append("章 ").append(escapeXml(chapter.getTitle())).append("</text></navLabel>\n");
            sb.append("      <content src=\"chapter_").append(chapter.getChapterNumber()).append(".xhtml\"/>\n");
            sb.append("    </navPoint>\n");
            order++;
        }

        sb.append("  </navMap>\n");
        sb.append("</ncx>\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private byte[] createCss() {
        String css = "body {\n" +
                "  font-family: 'Microsoft YaHei', 'SimSun', serif;\n" +
                "  line-height: 1.8;\n" +
                "  margin: 1em;\n" +
                "  text-align: justify;\n" +
                "}\n" +
                "h1 {\n" +
                "  text-align: center;\n" +
                "  font-size: 1.5em;\n" +
                "  margin-bottom: 1em;\n" +
                "}\n" +
                "h2 {\n" +
                "  font-size: 1.2em;\n" +
                "  margin-top: 2em;\n" +
                "  margin-bottom: 1em;\n" +
                "}\n" +
                ".synopsis {\n" +
                "  margin: 1em 0;\n" +
                "  padding: 0.5em;\n" +
                "  background: #f0f0f0;\n" +
                "}\n" +
                "p {\n" +
                "  margin: 0.5em 0;\n" +
                "}\n";
        return css.getBytes(StandardCharsets.UTF_8);
    }

    private byte[] createCoverHtml(Novel novel) {
        StringBuilder sb = new StringBuilder();

        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<!DOCTYPE html>\n");
        sb.append("<html xmlns=\"http://www.w3.org/1999/xhtml\">\n");
        sb.append("<head>\n");
        sb.append("  <title>").append(escapeXml(novel.getTitle())).append("</title>\n");
        sb.append("  <link rel=\"stylesheet\" type=\"text/css\" href=\"styles/style.css\"/>\n");
        sb.append("</head>\n");
        sb.append("<body>\n");
        sb.append("  <h1>").append(escapeXml(novel.getTitle())).append("</h1>\n");

        if (novel.getSynopsis() != null && !novel.getSynopsis().isEmpty()) {
            sb.append("  <div class=\"synopsis\">\n");
            sb.append("    <p><strong>简介：</strong></p>\n");
            sb.append("    <p>").append(escapeXml(novel.getSynopsis())).append("</p>\n");
            sb.append("  </div>\n");
        }

        sb.append("  <p><strong>总字数：</strong>").append(novel.getCurrentWordCount()).append("</p>\n");
        sb.append("</body>\n");
        sb.append("</html>\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private byte[] createChapterHtml(Chapter chapter) {
        StringBuilder sb = new StringBuilder();

        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<!DOCTYPE html>\n");
        sb.append("<html xmlns=\"http://www.w3.org/1999/xhtml\">\n");
        sb.append("<head>\n");
        sb.append("  <title>第").append(chapter.getChapterNumber()).append("章 ").append(escapeXml(chapter.getTitle())).append("</title>\n");
        sb.append("  <link rel=\"stylesheet\" type=\"text/css\" href=\"styles/style.css\"/>\n");
        sb.append("</head>\n");
        sb.append("<body>\n");
        sb.append("  <h2>第").append(chapter.getChapterNumber()).append("章 ").append(escapeXml(chapter.getTitle())).append("</h2>\n");

        if (chapter.getContent() != null && !chapter.getContent().isEmpty()) {
            // 将内容按段落分割，每段落一个<p>标签
            String[] paragraphs = chapter.getContent().split("\n");
            for (String paragraph : paragraphs) {
                if (!paragraph.trim().isEmpty()) {
                    sb.append("  <p>").append(escapeXml(paragraph)).append("</p>\n");
                }
            }
        }

        sb.append("</body>\n");
        sb.append("</html>\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeXml(String text) {
        if (text == null) return "";
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    /**
     * 获取导出文件名
     */
    public String getExportFileName(Long userId, Long novelId, String format) {
        Novel novel = novelRepository.findByIdAndUserId(novelId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        String sanitizedTitle = novel.getTitle()
                .replaceAll("[\\\\/:*?\"<>|]", "_")
                .replaceAll("\\s+", "_");

        return sanitizedTitle + "." + format.toLowerCase();
    }
}
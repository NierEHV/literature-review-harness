package com.example.literature.service;

import com.example.literature.domain.Literature;
import com.example.literature.repository.LiteratureRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 文献导入服务。
 */
@Service
public class ImportService {

    private final LiteratureRepository literatureRepository;

    @Autowired
    public ImportService(LiteratureRepository literatureRepository) {
        this.literatureRepository = literatureRepository;
    }

    /**
     * 上传PDF文件并提取元数据存储。
     *
     * @param file PDF文件
     * @return 保存的文献实体
     * @throws IOException 文件读取失败
     */
    public Literature importPdf(MultipartFile file) throws IOException {
        String text = extractTextFromPdf(file);
        // 简单提取标题和作者（实际需要更复杂的解析）
        String title = extractTitle(text);
        Set<String> authors = extractAuthors(text);
        String abstractText = extractAbstract(text);

        Literature literature = new Literature(title, authors, abstractText, file.getOriginalFilename());
        return literatureRepository.save(literature);
    }

    private String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractTitle(String text) {
        // 简单实现：取第一行非空行作为标题
        String[] lines = text.split("\\r?\\n");
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                return line.trim();
            }
        }
        return "Unknown Title";
    }

    private Set<String> extractAuthors(String text) {
        // 简单实现：查找包含"author"或"by"的行
        Set<String> authors = new HashSet<>();
        Pattern pattern = Pattern.compile("(?i)author[s]?:\\s*(.+)");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            String authorsLine = matcher.group(1);
            String[] names = authorsLine.split("[,;]");
            for (String name : names) {
                authors.add(name.trim());
            }
        }
        if (authors.isEmpty()) {
            authors.add("Unknown Author");
        }
        return authors;
    }

    private String extractAbstract(String text) {
        // 简单实现：查找包含"abstract"的部分
        String lower = text.toLowerCase();
        final int idx = lower.indexOf("abstract");
        if (idx >= 0) {
            // 取abstract后500个字符
            final int end = Math.min(idx + 500, text.length());
            return text.substring(idx, end).trim();
        }
        // 否则取前200个字符
        final int len = Math.min(200, text.length());
        return text.substring(0, len).trim() + "...";
    }
}
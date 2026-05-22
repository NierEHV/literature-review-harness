package com.example.literature.service;

import com.example.literature.domain.SearchResult;
import com.example.literature.repository.SearchResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 文献搜索服务。
 */
@Service
public class SearchService {

    private final SearchResultRepository searchResultRepository;
    private final Random random = new Random();

    @Autowired
    public SearchService(SearchResultRepository searchResultRepository) {
        this.searchResultRepository = searchResultRepository;
    }

    /**
     * 搜索文献。
     *
     * @param query 搜索词
     * @param sources 来源列表（例如：PubMed, Google Scholar）
     * @return 搜索结果列表
     */
    @Transactional
    public List<SearchResult> search(String query, List<String> sources) {
        // TODO: 实际调用学术搜索引擎API
        // 目前模拟返回结果
        List<SearchResult> results = simulateSearchResults(query, sources);

        // 保存搜索结果到数据库
        return searchResultRepository.saveAll(results);
    }

    /**
     * 模拟搜索结果的生成（用于开发和测试）。
     */
    private List<SearchResult> simulateSearchResults(String query, List<String> sources) {
        List<SearchResult> results = new ArrayList<>();

        // 如果没有指定来源，使用默认来源
        if (sources == null || sources.isEmpty()) {
            sources = List.of("PubMed", "arXiv", "Google Scholar");
        }

        // 为每个来源生成一些模拟结果
        for (String source : sources) {
            SearchResult.SearchSource sourceEnum = convertToSourceEnum(source);

            // 生成3-5个模拟结果
            int count = 3 + random.nextInt(3);
            for (int i = 1; i <= count; i++) {
                boolean accessible = random.nextDouble() > 0.3; // 70%可访问

                SearchResult result = new SearchResult(
                        query,
                        sourceEnum,
                        generateTitle(query, i),
                        generateAuthors(),
                        generateAbstract(query),
                        generateUrl(source, query, i),
                        accessible
                );

                results.add(result);
            }
        }

        return results;
    }

    /**
     * 将字符串来源转换为枚举。
     */
    private SearchResult.SearchSource convertToSourceEnum(String source) {
        try {
            return SearchResult.SearchSource.valueOf(source.toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            return SearchResult.SearchSource.OTHER;
        }
    }

    private String generateTitle(String query, int index) {
        String[] prefixes = {"A study of ", "Review of ", "Advances in ", "Recent developments in ", "Comparative analysis of "};
        String prefix = prefixes[random.nextInt(prefixes.length)];
        return prefix + query + " (Part " + index + ")";
    }

    private String generateAuthors() {
        String[] firstNames = {"Zhang", "Wang", "Li", "Liu", "Chen", "Yang", "Zhao", "Huang"};
        String[] lastNames = {"San", "Si", "Wu", "Wei", "Qi", "Ba", "Jiu", "Shi"};

        int authorCount = 1 + random.nextInt(3); // 1-3位作者
        StringBuilder authors = new StringBuilder();
        for (int i = 0; i < authorCount; i++) {
            if (i > 0) authors.append(", ");
            authors.append(firstNames[random.nextInt(firstNames.length)])
                   .append(" ")
                   .append(lastNames[random.nextInt(lastNames.length)]);
        }
        return authors.toString();
    }

    private String generateAbstract(String query) {
        return "This paper investigates " + query + ". We present a comprehensive analysis "
                + "and discuss the implications for future research. Our findings suggest "
                + "significant potential for further exploration in this area.";
    }

    private String generateUrl(String source, String query, int index) {
        String base = source.toLowerCase().replace(" ", "-");
        return "https://" + base + ".org/paper/" + query.toLowerCase().replace(" ", "-") + "-" + index;
    }

    /**
     * 获取搜索结果。
     */
    public List<SearchResult> getSearchResults() {
        return searchResultRepository.findAll();
    }

    /**
     * 根据查询词获取搜索结果。
     */
    public List<SearchResult> getResultsByQuery(String query) {
        return searchResultRepository.findByQuery(query);
    }

    /**
     * 获取不可访问的文献结果。
     */
    public List<SearchResult> getInaccessibleResults() {
        return searchResultRepository.findByAccessible(false);
    }

    /**
     * 获取尚未通知用户的不可访问文献。
     */
    public List<SearchResult> getUnnotifiedInaccessibleResults() {
        List<SearchResult> inaccessible = searchResultRepository.findByAccessible(false);
        List<SearchResult> unnotified = new ArrayList<>();
        for (SearchResult result : inaccessible) {
            if (!result.isNotified()) {
                unnotified.add(result);
            }
        }
        return unnotified;
    }

    /**
     * 通知用户付费或无法下载的文献。
     *
     * @param resultId 结果ID
     * @param userId 用户ID
     */
    @Transactional
    public void notifyUser(Long resultId, String userId) {
        SearchResult result = searchResultRepository.findById(resultId)
                .orElseThrow(() -> new IllegalArgumentException("Search result not found"));

        if (!result.isAccessible()) {
            // 标记为已通知
            result.setNotified(true);
            searchResultRepository.save(result);

            // TODO: 实际发送通知（邮件、站内消息）
            System.out.println("Notification sent to user " + userId +
                             " for inaccessible paper: " + result.getTitle());
        }
    }

    /**
     * 批量通知用户。
     */
    @Transactional
    public void batchNotifyUsers(List<Long> resultIds, String userId) {
        for (Long resultId : resultIds) {
            notifyUser(resultId, userId);
        }
    }
}
package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.news.NewsDto;
import com.fotonhanh.model.news.SearchNewsDto;
import com.fotonhanh.service.NewsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class NewsController {

    private final NewsService newsService;

    @GetMapping
    public ResultInfo<?> searchNews(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean published,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Long minViewCount,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        SearchNewsDto filter = SearchNewsDto.builder()
                .keyword(keyword)
                .categoryId(categoryId)
                .published(published)
                .featured(featured)
                .status(status)
                .author(author)
                .minViewCount(minViewCount)
                .tag(tag)
                .build();

        Pageable pageable = PageRequest.of(page, size);

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(newsService.searchNews(filter, pageable))
                .message("OK")
                .build();
    }

    @GetMapping("/{id}")
    public ResultInfo<?> getNewsById(@PathVariable Long id) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(newsService.getNewsById(id))
                .message("OK")
                .build();
    }

    @GetMapping("/slug/{slug}")
    public ResultInfo<?> getNewsBySlug(@PathVariable String slug) {
        NewsDto news = newsService.getNewsBySlug(slug);
        // Tăng view count khi xem chi tiết
        newsService.incrementViewCount(news.getNewsId());
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(news)
                .message("OK")
                .build();
    }

    @GetMapping("/featured")
    public ResultInfo<?> getFeaturedNews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(newsService.getFeaturedNews(PageRequest.of(page, size)))
                .message("OK")
                .build();
    }

    @GetMapping("/most-viewed")
    public ResultInfo<?> getMostViewedNews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(newsService.getMostViewedNews(PageRequest.of(page, size)))
                .message("OK")
                .build();
    }

    @GetMapping("/tag/{tag}")
    public ResultInfo<?> getNewsByTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(newsService.getNewsByTag(tag, PageRequest.of(page, size)))
                .message("OK")
                .build();
    }

    @PostMapping
    public ResultInfo<?> createNews(@Valid @RequestBody NewsDto dto) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(newsService.createNews(dto))
                .message("Tạo tin tức thành công")
                .build();
    }

    @PutMapping("/{id}")
    public ResultInfo<?> updateNews(@PathVariable Long id, @Valid @RequestBody NewsDto dto) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(newsService.updateNews(id, dto))
                .message("Cập nhật tin tức thành công")
                .build();
    }

    @DeleteMapping("/{id}")
    public ResultInfo<?> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xóa tin tức thành công")
                .build();
    }

    @PostMapping("/{id}/view")
    public ResultInfo<?> incrementViewCount(@PathVariable Long id) {
        newsService.incrementViewCount(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Đã tăng lượt xem")
                .build();
    }
}

package com.fotonhanh.model.contract;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginationResponse<T> {
    private List<T> data;  // List records cho page hiện tại
    private long totalCount;  // Tổng số records (sau filter/sort/search)
    private int currentPage;
    private int totalPages;
    private int pageSize;

    public PaginationResponse(List<T> data, long totalCount, int currentPage, int pageSize) {
        this.data = data;
        this.totalCount = totalCount;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalPages = (int) Math.ceil((double) totalCount / pageSize);
    }
}

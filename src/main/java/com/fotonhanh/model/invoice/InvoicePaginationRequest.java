package com.fotonhanh.model.invoice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class InvoicePaginationRequest {
    private String userName;           // provider username
    private String searchTerm;         // tìm theo invoice_code
    private String sortBy = "createdDate"; // mặc định
    private String sortDir = "DESC";   // mặc định
    private int currentPage = 1;
    private int pageSize = 10;
}

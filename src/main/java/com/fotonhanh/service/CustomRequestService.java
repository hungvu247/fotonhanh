package com.fotonhanh.service;

import com.fotonhanh.model.customrequest.*;
import org.springframework.data.domain.Page;

public interface CustomRequestService {
    CustomRequestResponseDto create(CreateCustomRequestDto payload, String token);
    CustomRequestResponseDto getById(Long id);
    Page<CustomRequestResponseDto> list(ListCustomRequestDto payload, String token);
    void sendQuote(Long requestId, QuoteRequestDto payload, String token);
    void reject(Long requestId, RejectRequestDto payload, String token);
    Page<CustomRequestResponseDto> listOwner(ListCustomRequestDto payload, String token);
    void approve(Long requestId, ApproveRequestDto payload, String token);
}

package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.customrequest.*;
import com.fotonhanh.repository.TypeServicePackageRepository;
import com.fotonhanh.service.CustomRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/custom-request")
public class CustomRequestController {

    private final CustomRequestService customRequestService;
    private final TypeServicePackageRepository typeServicePackageRepository;

    @PostMapping
    public ResultInfo<?> create(@RequestBody CreateCustomRequestDto payload,
                                @RequestHeader("Authorization") String token) {
        CustomRequestResponseDto data = customRequestService.create(payload, token);
        return ResultInfo.<Object>builder()
                .status(ResultInfo.RESULT_OK)
                .message("Created")
                .data(data)
                .build();
    }

    @GetMapping("/{id}")
    public ResultInfo<?> getById(@PathVariable Long id) {
        CustomRequestResponseDto data = customRequestService.getById(id);
        return ResultInfo.<Object>builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .build();
    }

    @PostMapping("/search")
    public ResultInfo<?> list(@RequestBody ListCustomRequestDto payload,
                              @RequestHeader("Authorization") String token) {
        // Defaults handled here for robustness
        if (payload.getPage() == null) payload.setPage(0);
        if (payload.getSize() == null) payload.setSize(10);

        Page<CustomRequestResponseDto> data = customRequestService.list(payload, token);
        return ResultInfo.<Object>builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .build();
    }

    @PostMapping("/user-search")
    public ResultInfo<?> getRequestByUserId(@RequestBody ListCustomRequestDto payload,
                                            @RequestHeader("Authorization") String token) {
        // Defaults handled here for robustness
        if (payload.getPage() == null) payload.setPage(0);
        if (payload.getSize() == null) payload.setSize(10);

        Page<CustomRequestResponseDto> data = customRequestService.listOwner(payload, token);
        return ResultInfo.<Object>builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .build();
    }

    @GetMapping("/types")
    public ResultInfo<?> getServiceTypes() {
        List<String> names = typeServicePackageRepository.findAll()
                .stream()
                .map(t -> t.getName())
                .distinct()
                .collect(Collectors.toList());

        return ResultInfo.<Object>builder()
                .status(ResultInfo.RESULT_OK)
                .data(names)
                .build();
    }

    @PostMapping("/{requestId}/quotes")
    public ResultInfo<?> sendQuote(@PathVariable Long requestId,
                                   @RequestBody QuoteRequestDto payload,
                                   @RequestHeader("Authorization") String token) {
        customRequestService.sendQuote(requestId, payload, token);
        return ResultInfo.<Object>builder()
                .status(ResultInfo.RESULT_OK)
                .message("Quote sent")
                .build();
    }


    @PostMapping("/{requestId}/approve")
    public ResultInfo<?> approve(@PathVariable Long requestId,
                                 @RequestBody ApproveRequestDto payload,
                                 @RequestHeader("Authorization") String token) {
        customRequestService.approve(requestId, payload, token);
        return ResultInfo.<Object>builder()
                .status(ResultInfo.RESULT_OK)
                .message("Request approved and service created")
                .build();
    }

    @PostMapping("/{requestId}/reject")
    public ResultInfo<?> reject(@PathVariable Long requestId,
                                @RequestBody RejectRequestDto payload,
                                @RequestHeader("Authorization") String token) {
        customRequestService.reject(requestId, payload, token);
        return ResultInfo.<Object>builder()
                .status(ResultInfo.RESULT_OK)
                .message("Request rejected")
                .build();
    }
}

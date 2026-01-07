package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.contract.PaginationResponse;
import com.fotonhanh.model.invoice.*;
import com.fotonhanh.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/invoice")
@Slf4j
public class InvoiceController {

    private final InvoiceService invoiceService;

    @PostMapping("/create-invoice")
    private ResultInfo<?> createInvoice(@RequestBody InvoiceCreationRequest request) {
        log.info("Invoice create request: {}", request);
        InvoiceResponse response = invoiceService.createInvoice(request);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(response)
                .build();
    }

    @GetMapping("/get-invoice/{bookingId}")
    private ResultInfo<?> getInvoice(@PathVariable("bookingId") Long id) {
        InvoiceResponse response = invoiceService.getInvoice(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(response)
                .build();
    }

    @GetMapping("/get-booking-without-invoice/{bookingId}")
    private ResultInfo<?> getBookingWithoutInvoice(@PathVariable("bookingId") Long id) {
        InvoiceResponse response = invoiceService.getBookingWithoutInvoice(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(response)
                .build();
    }


    @PostMapping("/get-completed-invoice")
    private ResultInfo<?> getCompletedInvoicesForProvider(@RequestBody InvoicePaginationRequest request) {
        PaginationResponse<InvoiceCompletedResponse> response = invoiceService.getCompletedInvoicesForProvider(request);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(response)
                .build();
    }

    @PostMapping("/get-booking-completed-without-invoice")
    private ResultInfo<?> getCompletedBookingWithoutInvoices(@RequestBody InvoicePaginationRequest request) {
        PaginationResponse<BookingWithoutInvoiceResponse> response = invoiceService.getCompletedBookingsWithoutInvoice(request);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(response)
                .build();
    }
}


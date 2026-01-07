package com.fotonhanh.service;

import com.fotonhanh.model.contract.PaginationResponse;
import com.fotonhanh.model.invoice.*;

public interface InvoiceService {
    InvoiceResponse createInvoice(InvoiceCreationRequest request);
    InvoiceResponse getInvoice(Long bookingId);
    InvoiceResponse getBookingWithoutInvoice(Long bookingId);
    PaginationResponse<InvoiceCompletedResponse> getCompletedInvoicesForProvider(
            InvoicePaginationRequest request);
    PaginationResponse<BookingWithoutInvoiceResponse> getCompletedBookingsWithoutInvoice(
            InvoicePaginationRequest request);
}

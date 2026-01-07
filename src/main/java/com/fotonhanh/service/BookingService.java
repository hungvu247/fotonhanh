package com.fotonhanh.service;


import com.fotonhanh.model.CheckoutResponseDto;
import com.fotonhanh.model.booking.*;
import com.fotonhanh.model.schedule.UpdateScheduleForBookingDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface BookingService {
    void changeStatusBooking(UpdateBookingDto payload);

    void confirmBooking(UpdateBookingDto payload);

    void rejectBooking(UpdateBookingDto payload);

    Page<BookingDto> getAll(SearchBookingDto payload, int page, int size, String token);

    void changeStatusPayment(UpdateBookingDto payload, int paymentStatus, int bookingStatus, int transactionStatus);

    void cancelRequest(Long id, String token);

    void cancelPendingBooking(Long bookingId);

    void completeByCustomer(Long bookingId);

    void waitPaymentFull(ShootDoneRequest payload);

    CheckoutResponseDto paymentRemain(RemainBookingDto payload, String token);

    void finishBooking(UpdateBookingDto payload);

    void markShootDone(UpdateBookingDto payload);

    void confirmPaidOffline(Long id);

    void cancelCancelRequest(Long id);

    void approveCancelRequest(Long id);

    void updateBookingSchedule(UpdateScheduleForBookingDto payload, String token);

    CheckoutResponseDto createBookings(List<CreateBookingDto> bookingDto, String token);

    void changeStatusPaymentMultiple(List<Long> ids, int paymentStatus, int bookingStatus, int transactionStatus);


    BookingDto getById(Long id, String token);

    void confirmMarkShootDone(UpdateBookingDto payload);
}

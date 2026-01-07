package com.fotonhanh.controller;

import com.fotonhanh.constant.BookingEnum;
import com.fotonhanh.constant.BookingStatus;
import com.fotonhanh.constant.PaymentStatus;
import com.fotonhanh.constant.TransactionStatus;
import com.fotonhanh.model.CheckoutResponseDto;
import com.fotonhanh.model.Request;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.booking.*;
import com.fotonhanh.model.schedule.UpdateScheduleForBookingDto;
import com.fotonhanh.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/booking")
public class
BookingController {

    private final BookingService bookingService;


    @PutMapping("/cancel-request")
    public ResultInfo<?> cancelRequestWithReason(@RequestBody CancelRequestDto payload) {
//        bookingService.cancelRequest(payload);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Đã gửi yêu cầu hủy")
//                .data(res)
                .build();
    }

    /**
     * /**
     * Thanh toán phần còn lại của các booking
     *
     * @param payload
     * @param token
     * @return
     */
    @PutMapping("/checkout-remaining")
    public ResultInfo<?> checkoutRemaining(@RequestBody RemainBookingDto payload,
                                           @RequestHeader("Authorization") String token) {
        CheckoutResponseDto data = bookingService.paymentRemain(payload, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Thanh toán thành công")
                .data(data)
                .build();
    }

    /**
     * 🔹 Lấy danh sách booking (phân trang + filter)
     */
    @PostMapping("/get-all")
    public ResultInfo<?> getAllBookings(
            @RequestBody Request<SearchBookingDto> payload,
            @RequestHeader("Authorization") String token) {

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(bookingService.getAll(
                        payload.getDataRequest(),
                        payload.getPageRequest().getPage(),
                        payload.getDataRequest().getSize(),
                        token))
                .build();
    }


    @GetMapping("/get-by-id/{id}")
    public ResultInfo<?> getBookingById(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(bookingService.getById(id, token))
                .build();
    }

    @PostMapping("/create-bookings")
    public ResultInfo<?> createBookings(
            @RequestBody List<CreateBookingDto> bookingDto,
            @RequestHeader("Authorization") String token) {

        CheckoutResponseDto data = bookingService.createBookings(bookingDto, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message(BookingEnum.BOOKING_SUCCESSFULLY.getMessage())
                .data(data)
                .build();
    }

    /**
     * chuyển trạng thái đã chụp xong
     *
     * @param payload
     * @return
     */
    @PutMapping("/mark-shoot-done")
    public ResultInfo<?> markShootDone(@RequestBody UpdateBookingDto payload) {
        bookingService.markShootDone(payload);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Ok")
                .build();
    }

    @PutMapping("/confirm-mark-shoot-done")
    public ResultInfo<?> confirmMarkShootDone(@RequestBody UpdateBookingDto payload) {
        bookingService.confirmMarkShootDone(payload);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Ok")
                .build();
    }

    /**
     * Chuyển trạng thái hoàn thành, tên sai do luồng cũ nhận tiền sau nhận ảnh
     *
     * @param payload
     * @return
     */
    @PutMapping("/wait-payment-full")
    public ResultInfo<?> confirmReceived(@RequestBody ShootDoneRequest payload) {
        bookingService.waitPaymentFull(payload);
        return ResultInfo.builder().build();
    }

    /**
     * 🔹 Studio xác nhận booking
     */
    @PutMapping("/confirm")
    public ResultInfo<?> confirmBooking(@RequestBody UpdateBookingDto payload) {
        bookingService.confirmBooking(payload);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xác nhận booking thành công")
                .build();
    }

    /**
     * 🔹 Studio từ chối booking / chấp nhận yêu cầu hủy
     */
    @PutMapping("/reject")
    public ResultInfo<?> rejectBooking(@RequestBody UpdateBookingDto payload) {
        bookingService.rejectBooking(payload);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Đã xử lý từ chối / hủy booking thành công")
                .build();
    }

    /**
     * 🔹 Khách hàng gửi yêu cầu hủy (booking CONFIRMED)
     */
    @PutMapping("/cancel-request/{id}")
    public ResultInfo<?> cancelRequest(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        bookingService.cancelRequest(id, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Đã gửi yêu cầu hủy thành công, vui lòng chờ studio xử lý")
                .build();
    }

    /**
     * 🔹 Khách hàng hủy booking khi chưa được xác nhận (PENDING)
     */
    @PutMapping("/cancel-pending/{id}")
    public ResultInfo<?> cancelPending(@PathVariable Long id) {
        bookingService.cancelPendingBooking(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Đã hủy booking khi đang chờ xác nhận")
                .build();
    }

    /**
     * 🔹 Thanh toán thành công (PayOS callback)
     */
    @PutMapping("/payment-successfully")
    public ResultInfo<?> paymentSuccess(@RequestBody UpdateBookingDto payload) {
        bookingService.changeStatusPayment(payload,
                PaymentStatus.COMPLETED.getValue(),
                BookingStatus.PENDING.getValue(),
                TransactionStatus.COMPLETED.getValue());
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Thanh toán thành công")
                .build();
    }

    @PutMapping("/payment-successfully-all")
    public ResultInfo<?> paymentSuccessMulti(@RequestBody List<Long> ids) {
        bookingService.changeStatusPaymentMultiple(ids, PaymentStatus.DEPOSIT_COMPLETE.getValue(),
                BookingStatus.PENDING.getValue(),
                TransactionStatus.COMPLETED.getValue());
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Thanh toán thành công")
                .build();
    }


    /**
     * api call back thanh toán phần còn lại thành cong
     *
     * @param payload
     * @return
     */
    @PutMapping("/payment-remain-successfully")
    public ResultInfo<?> paymentRemainSuccess(@RequestBody UpdateBookingDto payload) {
        bookingService.finishBooking(payload);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Thanh toán thành công")
                .build();
    }

    /**
     * 🔹 Thanh toán thất bại
     */
    @PutMapping("/payment-failed")
    public ResultInfo<?> paymentFailed(@RequestBody UpdateBookingDto payload) {
        bookingService.changeStatusPayment(payload,
                PaymentStatus.FAILED.getValue(),
                BookingStatus.CANCELLED.getValue(),
                TransactionStatus.CANCELLED.getValue());
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Thanh toán thất bại")
                .build();
    }


    @PutMapping("/payment-remaining-failed")
    public ResultInfo<?> paymentRemainingFailed(@RequestBody UpdateBookingDto payload) {
        bookingService.changeStatusPayment(payload,
                PaymentStatus.FAILED.getValue(),
                BookingStatus.CANCELLED.getValue(),
                TransactionStatus.CANCELLED.getValue());
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Thanh toán thất bại")
                .build();
    }

    @PutMapping("/payment-failed-all")
    public ResultInfo<?> paymentFailedMultiple(@RequestBody List<Long> ids) {
        bookingService.changeStatusPaymentMultiple(
                ids,
                PaymentStatus.FAILED.getValue(),
                BookingStatus.CANCELLED.getValue(),
                TransactionStatus.CANCELLED.getValue());
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Thanh toán thất bại")
                .build();
    }

    /**
     * xác nhận thanh toán offline
     *
     * @param id
     * @return
     */

    @PutMapping("/confirm-paid-offline/{id}")
    public ResultInfo<?> confirmPaidOffline(@PathVariable Long id) {
        bookingService.confirmPaidOffline(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xác nhận thành công")
                .build();
    }

    /**
     * Hủy yêu cầu hủy booking
     *
     * @param id
     * @return
     */
    @PutMapping("/cancel-cancel-request/{id}")
    public ResultInfo<?> cancelCancelRequest(@PathVariable Long id) {
        bookingService.cancelCancelRequest(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Tiếp tục đặt thành công")
                .build();
    }

    /**
     * Chấp nhận hủy booking
     *
     * @param id
     * @return
     */
    @PutMapping("/approve-cancel-request/{id}")
    public ResultInfo<?> approveCancelRequest(@PathVariable Long id) {
        bookingService.approveCancelRequest(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Tiếp tục đặt thành công")
                .build();
    }


    @PutMapping("/update-schedule")
    public ResultInfo<?> updateBookingSchedule(@RequestBody UpdateScheduleForBookingDto payload,
                                               @RequestHeader("Authorization") String token) {
        bookingService.updateBookingSchedule(payload, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Thay đổi lịch thành công")
                .build();
    }
}
package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.BookingEntity;
import com.fotonhanh.entity.InvoiceEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.mapper.InvoiceMapper;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.contract.PaginationResponse;
import com.fotonhanh.model.invoice.*;

import com.fotonhanh.repository.*;
import com.fotonhanh.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceMapper invoiceMapper;
    private final ServicePackageRepository servicePackageRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final double VAT_PERCENTAGE = 0.10;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "startDateTime", "endDateTime", "createdDate", "invoiceCode", "totalPrice"
    );

    @Override
    public InvoiceResponse createInvoice(InvoiceCreationRequest request) {
        log.info("Invoice creation request: {}", request.toString());
        InvoiceEntity invoiceEntity = new InvoiceEntity();

        String finalInvoiceCode = null;
        if (request.getInvoiceCode() != null && !request.getInvoiceCode().trim().isEmpty()) {
            String candidate = request.getInvoiceCode().trim().toUpperCase();
            if (invoiceRepository.existsByInvoiceCode(candidate)) {
                throw new BusinessException("Mã hóa đơn đã tồn tại: " + candidate);
            }
            finalInvoiceCode = candidate;
        }

        BookingEntity bookingEntity = bookingRepository.getFirstByBookingId(request.getBookingId());

        Number rawPrice = bookingEntity.getServicePackage().getPrice();
        if (rawPrice == null) {
            throw new BusinessException("Gói dịch vụ chưa có giá");
        }

        Double servicePrice = rawPrice.doubleValue();
        invoiceEntity.setTotalPrice(servicePrice);

        invoiceEntity.setCustomerProfile(bookingEntity.getCustomer().getBusinessProfile());
        invoiceEntity.setServicePackage(bookingEntity.getServicePackage());
        invoiceEntity.setBooking(bookingEntity);
        invoiceEntity.setDescription(request.getDescription());
        invoiceEntity.setDueDate(request.getDueDate());
        invoiceEntity.setReleaseDate(request.getReleaseDate());

        invoiceEntity.setInvoiceCode(finalInvoiceCode);

        log.info("Invoice: {}", invoiceEntity.toString());
        return invoiceMapper.toInvoiceResponse(invoiceRepository.save(invoiceEntity)) ;
    }

    @Override
    public InvoiceResponse getInvoice(Long bookingId) {
        log.info("Booking Id to get invoice: {}", bookingId);
        return invoiceRepository.findByBookingId(bookingId);
    }

    @Override
    public InvoiceResponse getBookingWithoutInvoice(Long bookingId) {
        log.info("Booking Id to get invoice: {}", bookingId);
        return invoiceRepository.findBookingByBookingId(bookingId);
    }

    @Override
    public PaginationResponse<InvoiceCompletedResponse> getCompletedInvoicesForProvider(InvoicePaginationRequest request) {
        try {
            validateSortParams(request.getSortBy(), request.getSortDir());

            int offset = getOffset(request.getPageSize(), request.getCurrentPage());
            log.info("Fetching completed invoices: page={}, size={}, offset={}, sortBy={}, sortDir={}, searchTerm={}",
                    request.getCurrentPage(), request.getPageSize(), offset,
                    request.getSortBy(), request.getSortDir(), request.getSearchTerm());

            // Lấy provider
            UserEntity provider = userRepository.getFirstByUsername(request.getUserName());
            if (provider == null || provider.getBusinessProfile() == null) {
                throw new BusinessException("Không tìm thấy ProviderId");
            }

            Long businessProfileId = provider.getBusinessProfile().getUserId();

            // 1. Lấy danh sách
            List<InvoiceCompletedResponse> invoices = invoiceRepository.findCompletedInvoicesForProvider(
                    businessProfileId,
                    request.getSearchTerm(),
                    request.getSortBy(),
                    request.getSortDir(),
                    request.getPageSize(),
                    offset
            );

            // 2. Đếm tổng
            Long totalCount = invoiceRepository.countCompletedInvoicesForProvider(
                    businessProfileId,
                    request.getSearchTerm()
            );

            log.info("Found {} invoices on page {} (total: {})", invoices.size(), request.getCurrentPage(), totalCount);

            // 3. Trả về phân trang
            return new PaginationResponse<>(
                    invoices,
                    totalCount,
                    request.getCurrentPage(),
                    getPageSizeOrDefault(request.getPageSize())
            );

        } catch (Exception e) {
            log.error("Error fetching completed invoices: {}", e.getMessage(), e);
            throw new BusinessException("Lỗi khi lấy danh sách hóa đơn hoàn thành!");
        }
    }

    @Override
    public PaginationResponse<BookingWithoutInvoiceResponse> getCompletedBookingsWithoutInvoice(InvoicePaginationRequest request) {
        try {
            validateSortParams(request.getSortBy(), request.getSortDir());

            int offset = getOffset(request.getPageSize(), request.getCurrentPage());
            log.info("Fetching completed invoices: page={}, size={}, offset={}, sortBy={}, sortDir={}, searchTerm={}",
                    request.getCurrentPage(), request.getPageSize(), offset,
                    request.getSortBy(), request.getSortDir(), request.getSearchTerm());

            UserEntity provider = userRepository.getFirstByUsername(request.getUserName());
            Long businessProfileId = provider.getBusinessProfile().getUserId();

            List<BookingWithoutInvoiceResponse> bookings = invoiceRepository.findCompletedBookingsWithoutInvoice(
                    businessProfileId, request.getSearchTerm(),
                    request.getSortBy(), request.getSortDir(),
                    request.getPageSize(), offset
            );

            Long totalCount = invoiceRepository.countCompletedBookingsWithoutInvoice(
                    businessProfileId, request.getSearchTerm()
            );

            return new PaginationResponse<>(bookings, totalCount, request.getCurrentPage(), request.getPageSize());
        } catch (Exception e) {
            throw new BusinessException("Lỗi khi lấy danh sách booking chưa có hóa đơn!");
        }
    }

    private void validateSortParams(String sortBy, String sortDir) {
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BusinessException("Trường sắp xếp không hợp lệ: " + sortBy);
        }
        if (!"ASC".equalsIgnoreCase(sortDir) && !"DESC".equalsIgnoreCase(sortDir)) {
            throw new BusinessException("Hướng sắp xếp phải là ASC hoặc DESC");
        }
    }

    private int getOffset(int pageSize, int currentPage) {
        return (currentPage - 1) * pageSize;
    }

    private int getPageSizeOrDefault(Integer pageSize) {
        return pageSize != null && pageSize > 0 ? pageSize : 10;
    }
}


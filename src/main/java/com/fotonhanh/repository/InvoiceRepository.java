package com.fotonhanh.repository;

import com.fotonhanh.entity.InvoiceEntity;
import com.fotonhanh.model.PageResponse;
import com.fotonhanh.model.contract.PaginationResponse;
import com.fotonhanh.model.invoice.BookingWithoutInvoiceResponse;
import com.fotonhanh.model.invoice.InvoiceCompletedResponse;
import com.fotonhanh.model.invoice.InvoiceResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Long> {

    boolean existsByInvoiceCode(String invoiceCode);

    @Query(
            value = """
            SELECT
            i.invoice_code AS invoiceCode,
            i.release_date AS releaseDate,
            i.due_date AS dueDate, 
            cu.full_name AS customerName,
            cu.email AS customerEmail,
            cu.phone AS customerPhoneNumber,
            bp.address AS customerAddress, 
            sp.name AS serviceName, 
            bp.name AS providerName,
            pu.email AS providerEmail, 
            sp.price AS servicePrice,
            b.start_schedule_date AS startDate,
            b.end_schedule_date AS endDate, 
            i.tax AS tax,
            i.total_price AS totalPrice 
        FROM invoice i
                 JOIN bookings b ON i.booking_id = b.booking_id 
                 JOIN users cu ON b.customer_id = cu.id 
                 JOIN business_profiles bp ON b.business_profile_id = bp.user_id
                 JOIN users pu ON bp.user_id = pu.id 
                 JOIN service_packages sp ON b.package_id = sp.package_id 
        WHERE b.booking_id = :bookingId
        """, nativeQuery = true
    )
    InvoiceResponse findByBookingId(@Param("bookingId") Long bookingId);
    @Query(
            value = """
            SELECT
                              i.invoice_code AS invoiceCode,
                              i.release_date AS releaseDate,
                              i.due_date AS dueDate,
                              cu.full_name AS customerName,
                              cu.email AS customerEmail,
                              cu.phone AS customerPhoneNumber,
                              bp.address AS customerAddress,
                              sp.name AS serviceName,
                              bp.name AS providerName,
                              pu.email AS providerEmail,
                              sp.price AS servicePrice,
                              b.start_schedule_date AS startDate,
                              b.end_schedule_date AS endDate,
                              i.tax AS tax,
                              i.total_price AS totalPrice
                          FROM bookings b
                                   JOIN users cu ON b.customer_id = cu.id  -- Giữ INNER cho các bảng bắt buộc
                                   JOIN business_profiles bp ON b.business_profile_id = bp.user_id
                                   JOIN users pu ON bp.user_id = pu.id
                                   JOIN service_packages sp ON b.package_id = sp.package_id
                                   LEFT JOIN invoice i ON i.booking_id = b.booking_id  -- LEFT JOIN để lấy booking dù chưa có invoice
                          WHERE b.booking_id = :bookingId
        """, nativeQuery = true
    )
    InvoiceResponse findBookingByBookingId(@Param("bookingId") Long bookingId);

    @Query(value = """
        SELECT 
            b.booking_id AS bookingId,
            b.status AS status,
            b.start_schedule_date AS startDateTime,
            b.end_schedule_date AS endDateTime,
            b.created_at AS createdDate,
            i.invoice_code AS invoiceCode,
            i.total_price AS totalPrice,
            i.tax AS tax
        FROM bookings b
        JOIN invoice i ON b.booking_id = i.booking_id
        WHERE b.status = 3 
          AND b.business_profile_id = :businessProfileId
          AND (:searchTerm IS NULL OR :searchTerm = '' OR i.invoice_code LIKE CONCAT('%', :searchTerm, '%'))
        ORDER BY 
            CASE 
                WHEN :sortBy = 'startDateTime' AND :sortDir = 'ASC' THEN b.start_schedule_date
                WHEN :sortBy = 'endDateTime' AND :sortDir = 'ASC' THEN b.end_schedule_date
                WHEN :sortBy = 'createdDate' AND :sortDir = 'ASC' THEN b.created_at
                WHEN :sortBy = 'invoiceCode' AND :sortDir = 'ASC' THEN i.invoice_code
                WHEN :sortBy = 'totalPrice' AND :sortDir = 'ASC' THEN i.total_price
            END ASC,
            CASE 
                WHEN :sortBy = 'startDateTime' AND :sortDir = 'DESC' THEN b.start_schedule_date
                WHEN :sortBy = 'endDateTime' AND :sortDir = 'DESC' THEN b.end_schedule_date
                WHEN :sortBy = 'createdDate' AND :sortDir = 'DESC' THEN b.created_at
                WHEN :sortBy = 'invoiceCode' AND :sortDir = 'DESC' THEN i.invoice_code
                WHEN :sortBy = 'totalPrice' AND :sortDir = 'DESC' THEN i.total_price
            END DESC
        LIMIT :pageSize OFFSET :offset
        """,
            nativeQuery = true)
    List<InvoiceCompletedResponse> findCompletedInvoicesForProvider(
            @Param("businessProfileId") Long businessProfileId,
            @Param("searchTerm") String searchTerm,
            @Param("sortBy") String sortBy,
            @Param("sortDir") String sortDir,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset
    );

    @Query(value = """
    SELECT 
        b.booking_id AS bookingId,
        b.status AS status,
        b.start_schedule_date AS startDateTime,
        b.end_schedule_date AS endDateTime,
        b.created_at AS createdDate,
        sp.name AS packageName
    FROM bookings b
    LEFT JOIN invoice i ON b.booking_id = i.booking_id
    JOIN service_packages sp ON sp.package_id = b.package_id
    WHERE b.status = 3
      AND i.booking_id IS NULL
      AND b.business_profile_id = :businessProfileId
      AND (:searchTerm IS NULL OR :searchTerm = '' OR sp.name LIKE CONCAT('%', :searchTerm, '%'))
            ORDER BY
               CASE
                   WHEN :sortBy = 'startDateTime' AND :sortDir = 'ASC' THEN b.start_schedule_date
                   WHEN :sortBy = 'endDateTime' AND :sortDir = 'ASC' THEN b.end_schedule_date
                   WHEN :sortBy = 'createdDate' AND :sortDir = 'ASC' THEN b.created_at
                   WHEN :sortBy = 'packageName' AND :sortDir = 'ASC' THEN sp.name
               END ASC,
               CASE
                   WHEN :sortBy = 'startDateTime' AND :sortDir = 'DESC' THEN b.start_schedule_date
                   WHEN :sortBy = 'endDateTime' AND :sortDir = 'DESC' THEN b.end_schedule_date
                   WHEN :sortBy = 'createdDate' AND :sortDir = 'DESC' THEN b.created_at
                   WHEN :sortBy = 'packageName' AND :sortDir = 'DESC' THEN sp.name
               END DESC
    LIMIT :pageSize OFFSET :offset
    """, nativeQuery = true)
    List<BookingWithoutInvoiceResponse> findCompletedBookingsWithoutInvoice(
            @Param("businessProfileId") Long businessProfileId,
            @Param("searchTerm") String searchTerm,
            @Param("sortBy") String sortBy,
            @Param("sortDir") String sortDir,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset
    );

    @Query(value = """
    SELECT COUNT(*)
    FROM bookings b
    LEFT JOIN invoice i ON b.booking_id = i.booking_id
    JOIN service_packages sp ON sp.package_id = b.package_id
    WHERE b.status = 3
      AND i.booking_id IS NULL
      AND b.business_profile_id = :businessProfileId
      AND (:searchTerm IS NULL OR :searchTerm = '' OR sp.name LIKE CONCAT('%', :searchTerm, '%'))
    """, nativeQuery = true)
    Long countCompletedBookingsWithoutInvoice(
            @Param("businessProfileId") Long businessProfileId,
            @Param("searchTerm") String searchTerm
    );

    // 2. ĐẾM TỔNG SỐ BẢN GHI (cho phân trang)
    @Query(value = """
        SELECT COUNT(*)
        FROM bookings b
        JOIN invoice i ON b.booking_id = i.booking_id
        WHERE b.status = 3 
          AND b.business_profile_id = :businessProfileId
          AND (:searchTerm IS NULL OR :searchTerm = '' OR i.invoice_code LIKE CONCAT('%', :searchTerm, '%'))
        """,
            nativeQuery = true)
    Long countCompletedInvoicesForProvider(
            @Param("businessProfileId") Long businessProfileId,
            @Param("searchTerm") String searchTerm
    );
}

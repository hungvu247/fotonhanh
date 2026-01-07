package com.fotonhanh.repository;

import com.fotonhanh.entity.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    TransactionEntity getFirstByBooking_BookingId(Long bookingId);

    List<TransactionEntity> findAllByCreatedByOrderByCreatedAtDesc(String username);

    TransactionEntity getFirstByTransactionId(Long transactionId);

    List<TransactionEntity> getByStatus(Integer status);

    @Query("""
                SELECT t FROM TransactionEntity t
                LEFT JOIN t.booking b
                LEFT JOIN b.businessProfile bp
                LEFT JOIN b.customer c
                WHERE 
                    (:typeOfTransaction IS NULL OR t.typeOfTransaction = :typeOfTransaction) AND 
                                (:status IS NULL OR t.status = :status)
                AND (
                    :keyword IS NULL OR
                    LOWER(t.createdBy) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    CAST(t.transactionId AS string) LIKE CONCAT('%', :keyword, '%') OR
                    CAST(b.bookingId AS string) LIKE CONCAT('%', :keyword, '%') OR
                    LOWER(bp.name) LIKE LOWER(CONCAT('%', :keyword, '%'))  OR 
                    LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))  OR 
                    CAST(t.amount AS string) LIKE CONCAT('%', :keyword, '%')     
                )
                ORDER BY t.createdAt DESC
            """)
    Page<TransactionEntity> searchTransactions(
            @Param("typeOfTransaction") Integer typeOfTransaction,
            @Param("status") Integer status,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query(value = """
    SELECT 
        COALESCE(SUM(t.amount), 0) AS totalRevenue,
        COUNT(t.transaction_id) AS totalTransactions,
        COUNT(CASE WHEN t.status = 1 THEN 1 END) AS successfulTransactions
    FROM transactions t
    WHERE (:startDate IS NULL OR DATE(t.created_at) >= :startDate)
      AND (:endDate IS NULL OR DATE(t.created_at) <= :endDate)
      AND (:status IS NULL OR t.status = :status)
      AND (:paymentMethod IS NULL OR t.payment_method = :paymentMethod)
    """, nativeQuery = true)
    List<Object[]> getTransactionOverviewRaw(  // đổi tên cho rõ
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate,
                                               @Param("status") Integer status,
                                               @Param("paymentMethod") Integer paymentMethod
    );

    // Biểu đồ theo thời gian
    @Query(value = """
        SELECT 
            DATE_FORMAT(t.created_at, :format) AS timePeriod,
            COUNT(t.transaction_id) AS transactionCount,
            COUNT(CASE WHEN t.status = 1 THEN 1 END) AS successfulCount,
            COALESCE(SUM(CASE WHEN t.status = 1 THEN t.amount ELSE 0 END), 0) AS totalAmount
        FROM transactions t
        WHERE (:startDate IS NULL OR DATE(t.created_at) >= :startDate)
          AND (:endDate IS NULL OR DATE(t.created_at) <= :endDate)
          AND (:status IS NULL OR t.status = :status)
          AND (:paymentMethod IS NULL OR t.payment_method = :paymentMethod)
        GROUP BY DATE_FORMAT(t.created_at, :format)
        ORDER BY timePeriod
        """, nativeQuery = true)
    List<Object[]> getTimeSeriesStats(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") Integer status,
            @Param("paymentMethod") Integer paymentMethod,
            @Param("format") String format
    );

    // Theo phương thức thanh toán
    @Query(value = """
        SELECT 
            CASE 
                WHEN t.payment_method = 0 THEN 'Thanh toán trực tiếp'
                WHEN t.payment_method = 1 THEN 'Thanh toán trực tuyến'
                WHEN t.payment_method = 2 THEN 'Thanh toán bằng số dư'
                ELSE 'Khác'
            END AS method,
            COUNT(t.transaction_id) AS count,
            COALESCE(SUM(CASE WHEN t.status = 1 THEN t.amount ELSE 0 END), 0) AS amount
        FROM transactions t
        WHERE (:startDate IS NULL OR DATE(t.created_at) >= :startDate)
          AND (:endDate IS NULL OR DATE(t.created_at) <= :endDate)
          AND (:status IS NULL OR t.status = :status)
        GROUP BY t.payment_method
        ORDER BY amount DESC
        """, nativeQuery = true)
    List<Object[]> getPaymentMethodStats(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") Integer status
    );

    // Danh sách giao dịch + search + filter + phân trang
    @Query(value = """
        SELECT t.* FROM transactions t
        LEFT JOIN bookings b ON t.booking_id = b.booking_id
        WHERE (:startDate IS NULL OR DATE(t.created_at) >= :startDate)
          AND (:endDate IS NULL OR DATE(t.created_at) <= :endDate)
          )
          AND (:status IS NULL OR t.status = :status)
          AND (:paymentMethod IS NULL OR t.payment_method = :paymentMethod)
          AND (:search IS NULL OR :search = '' 
               OR CAST(t.booking_id AS CHAR) LIKE CONCAT('%', :search, '%')
               OR t.to_account_number LIKE CONCAT('%', :search, '%'))
        ORDER BY t.created_at DESC
        """,
            countQuery = "SELECT COUNT(*) FROM transactions t ... (cùng điều kiện WHERE)",
            nativeQuery = true)
    Page<TransactionEntity> searchTransactions(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") Integer status,
            @Param("paymentMethod") Integer paymentMethod,
            @Param("search") String search,
            Pageable pageable
    );
}

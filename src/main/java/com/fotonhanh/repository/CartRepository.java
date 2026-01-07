package com.fotonhanh.repository;

import com.fotonhanh.entity.CartEntity;
import com.fotonhanh.entity.ServiceCartEntity;
import com.fotonhanh.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CartRepository extends JpaRepository<CartEntity, Long> {
    CartEntity getFirstByCreatedBy(String token);

    @Query("SELECT c FROM CartEntity c WHERE c.customer.id = :customerId")
    CartEntity getFirstByCustomerId(@Param("customerId") Long customerId);

    Long countByCustomer(UserEntity customer);
    @Query("SELECT COUNT(s) FROM ServiceCartEntity s WHERE s.cart.cartId = :cartId")
    Long countByCartId(@Param("cartId")Long cartId);
}

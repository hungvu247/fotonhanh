package com.fotonhanh.service;

import com.fotonhanh.model.cart.AddToCartDTO;
import com.fotonhanh.model.cart.CartDTO;

import java.util.List;

public interface CartService {
    void addToCart(List<AddToCartDTO> payload, String token);

    void delete(List<Long> payload, String token);

    void updateCart(List<AddToCartDTO> payload, String token);

    CartDTO getCart(String token);

    Long getNumberInCart(String token);
}

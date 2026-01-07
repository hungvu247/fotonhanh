package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.cart.AddToCartDTO;
import com.fotonhanh.model.cart.CartDTO;
import com.fotonhanh.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    @GetMapping("/get-num-cart")
    public ResultInfo<?> getNumberInCart(@RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .data(cartService.getNumberInCart(token))
                .status(ResultInfo.RESULT_OK)
                .build();
    }

    @PostMapping("/add-to-cart")
    public ResultInfo<?> addToCart(@RequestBody List<AddToCartDTO> payload,
                                   @RequestHeader("Authorization") String token) {
        cartService.addToCart(payload, token);
        return ResultInfo.builder()
                .message("Thêm vào giỏ hàng thành công")
                .status(ResultInfo.RESULT_OK)
                .build();
    }

    @DeleteMapping("/delete")
    public ResultInfo<?> deleteFromCart(@RequestBody List<Long> payload,
                                        @RequestHeader("Authorization") String token) {
        cartService.delete(payload, token);
        return ResultInfo.builder()
                .message("ok")
                .status(ResultInfo.RESULT_OK)
                .build();
    }

    @PutMapping("/update-cart")
    public ResultInfo<?> updateCartItem(@RequestBody List<AddToCartDTO> payload,
                                        @RequestHeader("Authorization") String token) {
        cartService.updateCart(payload, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("ok")
                .build();
    }

    @GetMapping("/get-all")
    public ResultInfo<?> getCart(@RequestHeader("Authorization") String token) {
        CartDTO result = cartService.getCart(token);
        return ResultInfo.builder()
                .data(result)
                .status(ResultInfo.RESULT_OK)
                .message("ok")
                .build();
    }

}

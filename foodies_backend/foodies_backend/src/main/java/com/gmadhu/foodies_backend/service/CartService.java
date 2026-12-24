package com.gmadhu.foodies_backend.service;

import com.gmadhu.foodies_backend.dto.CartRequest;
import com.gmadhu.foodies_backend.dto.CartResponse;

public interface CartService {

    CartResponse addToCart(CartRequest request);

    CartResponse getCart();

    void clearCart();

    CartResponse removeFromCart(CartRequest cartRequest);
}
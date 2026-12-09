package com.example.book.service;

import com.example.book.domain.Order;
import com.example.book.dto.PaymentCheckout;

public interface PaymentProvider {
    PaymentCheckout createCheckout(Order order);
    boolean isConfigured();
    boolean verifyPayment(String providerReference, Long orderId);
}

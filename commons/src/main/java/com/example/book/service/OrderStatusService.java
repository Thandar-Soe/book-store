package com.example.book.service;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.book.domain.Order;
import com.example.book.domain.OrderStatus;
import com.example.book.domain.OrderStatusHistory;
import com.example.book.domain.PaymentStatus;
import com.example.book.exception.ResourceNotFoundException;
import com.example.book.repository.OrderRepository;
import com.example.book.repository.OrderStatusHistoryRepository;

@Service
public class OrderStatusService {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS;

    static {
        ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);
        ALLOWED_TRANSITIONS.put(OrderStatus.PENDING_PAYMENT,
                EnumSet.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.CONFIRMED,
                EnumSet.of(OrderStatus.PROCESSING, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.PROCESSING,
                EnumSet.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.SHIPPED,
                EnumSet.of(OrderStatus.DELIVERED));
        ALLOWED_TRANSITIONS.put(OrderStatus.DELIVERED, EnumSet.noneOf(OrderStatus.class));
        ALLOWED_TRANSITIONS.put(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class));
    }

    public OrderStatusService(OrderRepository orderRepository,
                              OrderStatusHistoryRepository historyRepository) {
        this.orderRepository = orderRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderStatusHistory> getHistory(Long orderId) {
        Order order = getOrder(orderId);
        return historyRepository.findByOrderOrderByChangedAtAsc(order);
    }

    @Transactional
    public Order changeStatus(Long orderId, OrderStatus newStatus, String changedBy, String note) {
        Order order = getOrder(orderId);

        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.get(order.getStatus());
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new IllegalStateException("Cannot change order from " + order.getStatus()
                    + " to " + newStatus);
        }

        if (newStatus == OrderStatus.CANCELLED && order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Paid orders must be refunded before cancellation.");
        }
        if (newStatus == OrderStatus.CONFIRMED && order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new IllegalStateException("Order must be paid before it can be confirmed.");
        }
        if (EnumSet.of(OrderStatus.PROCESSING, OrderStatus.SHIPPED, OrderStatus.DELIVERED).contains(newStatus)
                && order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new IllegalStateException("Only paid orders can move through fulfillment.");
        }

        order.setStatus(newStatus);
        if (newStatus == OrderStatus.CANCELLED && order.getPaymentStatus() != PaymentStatus.REFUNDED) {
            order.setPaymentStatus(PaymentStatus.CANCELLED);
        }

        orderRepository.save(order);
        historyRepository.save(new OrderStatusHistory(order, newStatus, changedBy, note));
        return order;
    }

    private Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }
}

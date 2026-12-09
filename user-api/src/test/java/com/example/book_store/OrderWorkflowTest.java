package com.example.book_store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.book.domain.Order;
import com.example.book.domain.OrderStatus;
import com.example.book.domain.OrderStatusHistory;
import com.example.book.domain.PaymentStatus;
import com.example.book.repository.BookRepository;
import com.example.book.repository.CartItemRepository;
import com.example.book.repository.OrderRepository;
import com.example.book.repository.OrderStatusHistoryRepository;
import com.example.book.service.CartOrderService;
import com.example.book.service.OrderStatusService;

@ExtendWith(MockitoExtension.class)
class OrderWorkflowTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderStatusHistoryRepository historyRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @InjectMocks
    private OrderStatusService orderStatusService;

    @Test
    void adminCannotConfirmAnUnpaidOrder() {
        Order order = new Order();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class,
                () -> orderStatusService.changeStatus(1L, OrderStatus.CONFIRMED, "ADMIN", ""));

        verify(orderRepository, never()).save(any(Order.class));
        verify(historyRepository, never()).save(any(OrderStatusHistory.class));
    }

    @Test
    void paymentSuccessLeavesOrderPendingForManualAdminConfirmation() {
        Order order = new Order();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        cartOrderService().confirmPayment(1L);

        assertEquals(PaymentStatus.PAID, order.getPaymentStatus());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        verify(orderRepository).save(order);
        verify(historyRepository, never()).save(any(OrderStatusHistory.class));
    }

    @Test
    void adminCanConfirmPaidPendingOrderAndHistoryIsManual() {
        Order order = new Order();
        order.setPaymentStatus(PaymentStatus.PAID);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        Order changed = orderStatusService.changeStatus(1L, OrderStatus.CONFIRMED, "ADMIN", "Payment checked");

        assertEquals(OrderStatus.CONFIRMED, changed.getStatus());
        ArgumentCaptor<OrderStatusHistory> history = ArgumentCaptor.forClass(OrderStatusHistory.class);
        verify(historyRepository).save(history.capture());
        assertEquals(OrderStatus.CONFIRMED, history.getValue().getStatus());
        assertEquals("ADMIN", history.getValue().getChangedBy());
        assertEquals("Payment checked", history.getValue().getNote());
    }

    @Test
    void pendingCheckoutCancellationUpdatesStatusAndHistory() {
        Order order = new Order();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        CartOrderService service = cartOrderService();

        service.cancelPayment(1L);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(PaymentStatus.CANCELLED, order.getPaymentStatus());
        ArgumentCaptor<OrderStatusHistory> history = ArgumentCaptor.forClass(OrderStatusHistory.class);
        verify(historyRepository).save(history.capture());
        assertEquals(OrderStatus.CANCELLED, history.getValue().getStatus());
        assertEquals("CUSTOMER", history.getValue().getChangedBy());
    }

    @Test
    void latePaymentCannotConfirmACancelledOrder() {
        Order order = new Order();
        order.setStatus(OrderStatus.CANCELLED);
        order.setPaymentStatus(PaymentStatus.CANCELLED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class, () -> cartOrderService().confirmPayment(1L));

        verify(bookRepository, never()).findByIdForUpdate(anyLong());
        verify(cartItemRepository, never()).deleteByUser(any());
    }

    @Test
    void checkoutCannotCancelAnAlreadyPaidOrder() {
        Order order = new Order();
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentStatus(PaymentStatus.PAID);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class, () -> cartOrderService().cancelPayment(1L));

        verify(orderRepository, never()).save(any(Order.class));
        verify(historyRepository, never()).save(any(OrderStatusHistory.class));
    }

    @Test
    void fulfillmentRequiresPaidOrder() {
        Order order = new Order();
        order.setStatus(OrderStatus.CONFIRMED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class,
                () -> orderStatusService.changeStatus(1L, OrderStatus.PROCESSING, "ADMIN", ""));

        verify(orderRepository, never()).save(any(Order.class));
        verify(historyRepository, never()).save(any(OrderStatusHistory.class));
    }

    private CartOrderService cartOrderService() {
        return new CartOrderService(
                cartItemRepository,
                orderRepository,
                bookRepository,
                null,
                null,
                null,
                null,
                historyRepository
        );
    }
}
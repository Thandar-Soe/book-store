package com.example.book.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.book.domain.Address;
import com.example.book.domain.BankInfo;
import com.example.book.domain.Book;
import com.example.book.domain.CartItem;
import com.example.book.domain.Order;
import com.example.book.domain.OrderItem;
import com.example.book.domain.OrderStatus;
import com.example.book.domain.OrderStatusHistory;
import com.example.book.domain.PaymentStatus;
import com.example.book.domain.User;
import com.example.book.dto.CheckoutRequest;
import com.example.book.dto.PaymentCheckout;
import com.example.book.exception.ResourceNotFoundException;
import com.example.book.repository.AddressRepository;
import com.example.book.repository.BankInfoRepository;
import com.example.book.repository.BookRepository;
import com.example.book.repository.CartItemRepository;
import com.example.book.repository.OrderRepository;
import com.example.book.repository.OrderStatusHistoryRepository;
import com.example.book.repository.UserRepository;

@Service
public class CartOrderService {

    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final BankInfoRepository bankInfoRepository;
    private final PaymentProvider paymentProvider;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;

    public CartOrderService(CartItemRepository cartItemRepository,
                            OrderRepository orderRepository,
                            BookRepository bookRepository,
                            UserRepository userRepository,
                            AddressRepository addressRepository,
                            BankInfoRepository bankInfoRepository,
                            PaymentProvider paymentProvider,
                            OrderStatusHistoryRepository orderStatusHistoryRepository) {
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.bankInfoRepository = bankInfoRepository;
        this.paymentProvider = paymentProvider;
        this.orderStatusHistoryRepository = orderStatusHistoryRepository;
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }

    @Transactional(readOnly = true)
    public List<CartItem> getCartItems(String username) {
        User user = getUserByUsername(username);
        return cartItemRepository.findByUserOrderByIdAsc(user);
    }

    @Transactional(readOnly = true)
    public int getCartCount(String username) {
        if (username == null || username.isBlank()) {
            return 0;
        }
        return userRepository.findByUsername(username)
                .map(cartItemRepository::sumQuantityByUser)
                .orElse(0);
    }

    @Transactional
    public void addToCart(String username, Long bookId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        User user = getUserByUsername(username);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));

        if (!book.isAvailable() || book.getStock() <= 0) {
            throw new IllegalStateException("This book is currently out of stock.");
        }

        CartItem item = cartItemRepository.findByUserAndBook(user, book)
                .orElseGet(() -> new CartItem(user, book, 0));

        int newQuantity = item.getQuantity() + quantity;
        if (newQuantity > book.getStock()) {
            throw new IllegalStateException(
                    "Only " + book.getStock() + " copy/copies available for \"" + book.getTitle() + "\"."
            );
        }

        item.setQuantity(newQuantity);
        cartItemRepository.save(item);
    }

    @Transactional
    public void updateCartItemQuantity(String username, Long cartItemId, int quantity) {
        User user = getUserByUsername(username);
        CartItem item = cartItemRepository.findByIdAndUser(cartItemId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return;
        }

        Book book = item.getBook();
        if (!book.isAvailable() || quantity > book.getStock()) {
            throw new IllegalStateException(
                    "Only " + book.getStock() + " copy/copies available for \"" + book.getTitle() + "\"."
            );
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    @Transactional
    public void removeCartItem(String username, Long cartItemId) {
        User user = getUserByUsername(username);
        CartItem item = cartItemRepository.findByIdAndUser(cartItemId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        cartItemRepository.delete(item);
    }

    @Transactional
    public Order placeOrder(String username, CheckoutRequest checkout) {
        User user = getUserByUsername(username);
        List<CartItem> cartItems = cartItemRepository.findByUserOrderByIdAsc(user);

        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Your cart is empty.");
        }

        Address deliveryAddress;
        if (checkout.getAddressId() != null) {
            deliveryAddress = addressRepository.findByIdAndUser(checkout.getAddressId(), user)
                    .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + checkout.getAddressId()));
        } else {
            if (checkout.getRecipientName() == null || checkout.getRecipientName().isBlank()
                    || checkout.getPhone() == null || checkout.getPhone().isBlank()
                    || checkout.getAddressLine1() == null || checkout.getAddressLine1().isBlank()
                    || checkout.getCity() == null || checkout.getCity().isBlank()
                    || checkout.getState() == null || checkout.getState().isBlank()
                    || checkout.getPostalCode() == null || checkout.getPostalCode().isBlank()
                    || checkout.getCountry() == null || checkout.getCountry().isBlank()) {
                throw new IllegalArgumentException("Please select a saved address or complete the delivery address.");
            }

            deliveryAddress = new Address();
            deliveryAddress.setUser(user);
            deliveryAddress.setRecipientName(checkout.getRecipientName());
            deliveryAddress.setPhone(checkout.getPhone());
            deliveryAddress.setAddressLine1(checkout.getAddressLine1());
            deliveryAddress.setAddressLine2(checkout.getAddressLine2());
            deliveryAddress.setCity(checkout.getCity());
            deliveryAddress.setState(checkout.getState());
            deliveryAddress.setPostalCode(checkout.getPostalCode());
            deliveryAddress.setCountry(checkout.getCountry());
            deliveryAddress.setLabel("Checkout Address");

            if (Boolean.TRUE.equals(checkout.getSaveAddress())) {
                if (addressRepository.findByUserOrderByIdDesc(user).isEmpty()) {
                    deliveryAddress.setDefaultAddress(true);
                }
            }
            deliveryAddress = addressRepository.save(deliveryAddress);
        }

        BankInfo bankInfo = new BankInfo();
        bankInfo.setUser(user);
        bankInfo.setAccountHolderName(checkout.getAccountHolderName());
        bankInfo.setBankName(checkout.getBankName());
        bankInfo.setAccountLastFour(checkout.getAccountLastFour());
        bankInfo = bankInfoRepository.save(bankInfo);

        Order order = new Order(user, deliveryAddress, bankInfo);

        for (CartItem cartItem : cartItems) {
            Book book = bookRepository.findByIdForUpdate(cartItem.getBook().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Book no longer exists."));

            int requestedQty = cartItem.getQuantity();
            if (!book.isAvailable() || book.getStock() < requestedQty) {
                throw new IllegalStateException(
                        "Insufficient stock for \"" + book.getTitle() + "\". Available: " + book.getStock()
                );
            }

            order.addItem(new OrderItem(book, requestedQty));
        }

        Order savedOrder = orderRepository.save(order);
        orderStatusHistoryRepository.save(new OrderStatusHistory(
            savedOrder,
            OrderStatus.PENDING_PAYMENT,
            "SYSTEM",
            "Order created; awaiting payment."
        ));
        return savedOrder;  
    }

    @Transactional
    public PaymentCheckout createPaymentCheckout(Long orderId) {
        Order order = getOrderById(orderId);
        if (order.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException("This order is not awaiting payment.");
        }

        PaymentCheckout checkout = paymentProvider.createCheckout(order);
        order.setPaymentProvider(paymentProvider.isConfigured() ? "STRIPE" : "DEMO");
        order.setPaymentReference(checkout.providerReference());
        orderRepository.save(order);
        return checkout;
    }

    @Transactional
    public Order confirmPayment(Long orderId) {
        Order order = getOrderById(orderId);
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            return order;
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT
                || order.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be confirmed by payment.");
        }

        for (com.example.book.domain.OrderItem orderItem : order.getItems()) {
            Book book = bookRepository.findByIdForUpdate(orderItem.getBook().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book no longer exists: "
                            + orderItem.getBook().getId()));

            if (!book.isAvailable() || book.getStock() < orderItem.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for \"" + orderItem.getBookTitleSnapshot() + "\"");
            }

            int stock = book.getStock() - orderItem.getQuantity();
            book.setStock(stock);
            book.setAvailable(stock > 0);
            bookRepository.save(book);
        }

        order.setPaymentStatus(PaymentStatus.PAID);
        cartItemRepository.deleteByUser(order.getUser());
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelPayment(Long orderId) {
        Order order = getOrderById(orderId);
        if (order.getStatus() == OrderStatus.CANCELLED
                && order.getPaymentStatus() == PaymentStatus.CANCELLED) {
            return order;
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT
                || order.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException("Only pending unpaid orders can be cancelled from checkout.");
        }

        order.setPaymentStatus(PaymentStatus.CANCELLED);
        order.setStatus(OrderStatus.CANCELLED);
        orderStatusHistoryRepository.save(new OrderStatusHistory(
                order,
                OrderStatus.CANCELLED,
                "CUSTOMER",
                "Payment cancelled during checkout."
        ));
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> getUserOrders(String username) {
        User user = getUserByUsername(username);
        List<Order> orders = orderRepository.findByUserOrderByCreatedAtDesc(user);
        orders.forEach(order -> order.getStatusHistory().size());
        return orders;
    }

    @Transactional(readOnly = true)
    public BigDecimal getCartTotal(String username) {
        return getCartItems(username).stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();
        orders.forEach(order -> order.getStatusHistory().size());
        return orders;
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        order.getStatusHistory().size();
        return order;
    }

    @Transactional
    public Order verifyAndConfirmPayment(Long orderId, String providerReference) {
        Order order = getOrderById(orderId);
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            return order;
        }
        if (!paymentProvider.verifyPayment(providerReference, orderId)) {
            throw new IllegalStateException("Payment could not be verified.");
        }
        return confirmPayment(orderId);
    }
}
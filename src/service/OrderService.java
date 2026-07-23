package service;

import enums.OrderStatus;
import enums.PaymentMethod;
import exceptions.PaymentFailedException;
import exceptions.RestaurantClosedException;
import interfaces.PaymentStrategy;
import model.Customer;
import model.Order;
import model.OrderItem;
import model.Cart;
import model.CartItem;
import model.Coupon;
import model.Payment;
import model.Restaurant;
import model.Person;
import repository.OrderRepository;
import repository.RepositoryFactory;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service managing customer checkouts, status tracking, and order history.
 */
public class OrderService {
    private final OrderRepository orderRepo;
    private final RestaurantService restaurantService;
    private final PaymentService paymentService;
    private final CouponService couponService;
    private final NotificationService notificationService;

    public OrderService() {
        this.orderRepo = RepositoryFactory.getOrderRepository();
        this.restaurantService = new RestaurantService();
        this.paymentService = new PaymentService();
        this.couponService = new CouponService();
        this.notificationService = new NotificationService();
    }

    /**
     * Places a customer order: validates cart, applies coupon, executes payment, clears cart, and schedules tracking threads.
     */
    public synchronized Order placeOrder(Customer customer, Cart cart, Coupon coupon, PaymentMethod paymentMethod, PaymentStrategy paymentStrategy, int addressId, String addressText) throws Exception {
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty.");
        }
        
        int restaurantId = cart.getItems().get(0).getItem().getRestaurantId();
        Restaurant rest = restaurantService.getRestaurantById(restaurantId);
        if (rest == null || rest.getStatus() == enums.RestaurantStatus.CLOSED) {
            throw new RestaurantClosedException("The restaurant is currently closed.");
        }

        // Create Order header
        Order order = new Order();
        order.setCustomerId(customer.getId());
        order.setCustomerName(customer.getName());
        order.setRestaurantId(restaurantId);
        order.setRestaurantName(rest.getName());
        order.setAddressId(addressId);
        order.setAddressSnapshot(addressText);
        order.setOrderTime(LocalDateTime.now());
        order.setStatus(OrderStatus.PLACED);

        double subtotal = cart.getSubtotal();
        double tax = cart.getTax();
        double deliveryFee = cart.getDeliveryFee();
        double discount = 0.0;
        
        if (coupon != null) {
            couponService.validateCoupon(coupon.getCode(), subtotal);
            discount = couponService.calculateDiscount(subtotal, coupon);
            order.setCouponCode(coupon.getCode());
        }
        
        double grandTotal = subtotal + tax + deliveryFee - discount;
        if (grandTotal < 0) grandTotal = 0.0;

        order.setSubtotal(subtotal);
        order.setTax(tax);
        order.setDeliveryFee(deliveryFee);
        order.setDiscount(discount);
        order.setGrandTotal(grandTotal);

        // Convert cart items to historical line item snapshots
        for (CartItem ci : cart.getItems()) {
            OrderItem oi = new OrderItem(0, 0, ci.getItem().getId(), ci.getItem().getName(), ci.getItem().getPrice(), ci.getQuantity());
            order.addOrderItem(oi);
        }

        // Persist order to fetch auto-generated ID
        boolean saved = orderRepo.save(order);
        if (!saved) {
            throw new Exception("Could not save order record to repository.");
        }

        // Execute payment strategy
        try {
            Payment pay = paymentService.processPayment(order.getId(), customer.getId(), grandTotal, paymentMethod, paymentStrategy);
            order.setPaymentId(pay.getId());
            orderRepo.save(order); // Save update with payment ID reference
        } catch (PaymentFailedException e) {
            // Cancel order if checkout fails
            orderRepo.updateStatus(order.getId(), OrderStatus.CANCELLED);
            throw e;
        }

        // Flush active cart items
        cart.clear();

        // Broadcast notifications
        notificationService.sendNotification(customer, "Order Placed", "Your order from " + rest.getName() + " has been placed successfully!", enums.NotificationType.ORDER_STATUS);

        Person owner = RepositoryFactory.getCustomerRepository().findById(rest.getOwnerId());
        if (owner != null) {
            notificationService.sendNotification(owner, "New Order Received", "Order ID #" + order.getId() + " has been received from " + customer.getName(), enums.NotificationType.ORDER_STATUS);
        }

        // Trigger asynchronous multi-threaded simulation pipeline
        SimulationEngine.startSimulation(order);

        return order;
    }

    public Order getOrderById(int id) {
        return orderRepo.findById(id);
    }

    public List<Order> getCustomerOrders(int customerId) {
        return orderRepo.findByCustomerId(customerId);
    }

    public List<Order> getRestaurantOrders(int restaurantId) {
        return orderRepo.findByRestaurantId(restaurantId);
    }

    public boolean updateOrderStatus(int orderId, OrderStatus status) {
        return orderRepo.updateStatus(orderId, status);
    }

    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }
}

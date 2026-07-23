package repository;

import database.DatabaseConnection;

/**
 * Factory class to instantiate repositories based on application execution mode (DATABASE vs DEMO).
 */
public class RepositoryFactory {

    private static CustomerRepository customerRepository;
    private static RestaurantRepository restaurantRepository;
    private static MenuRepository menuRepository;
    private static OrderRepository orderRepository;
    private static ReviewRepository reviewRepository;
    private static CouponRepository couponRepository;
    private static PaymentRepository paymentRepository;
    private static DeliveryRepository deliveryRepository;
    private static WalletRepository walletRepository;

    private static boolean isDatabaseMode() {
        DatabaseConnection dbConn = DatabaseConnection.getInstance();
        return dbConn.isDbAvailable() && dbConn.getAppMode().equalsIgnoreCase("DATABASE");
    }

    public static synchronized CustomerRepository getCustomerRepository() {
        if (customerRepository == null) {
            if (isDatabaseMode()) {
                customerRepository = new JdbcCustomerRepository();
            } else {
                customerRepository = new MockCustomerRepository();
            }
        }
        return customerRepository;
    }

    public static synchronized RestaurantRepository getRestaurantRepository() {
        if (restaurantRepository == null) {
            if (isDatabaseMode()) {
                restaurantRepository = new JdbcRestaurantRepository();
            } else {
                restaurantRepository = new MockRestaurantRepository();
            }
        }
        return restaurantRepository;
    }

    public static synchronized MenuRepository getMenuRepository() {
        if (menuRepository == null) {
            if (isDatabaseMode()) {
                menuRepository = new JdbcMenuRepository();
            } else {
                menuRepository = new MockMenuRepository();
            }
        }
        return menuRepository;
    }

    public static synchronized OrderRepository getOrderRepository() {
        if (orderRepository == null) {
            if (isDatabaseMode()) {
                orderRepository = new JdbcOrderRepository();
            } else {
                orderRepository = new MockOrderRepository();
            }
        }
        return orderRepository;
    }

    public static synchronized ReviewRepository getReviewRepository() {
        if (reviewRepository == null) {
            if (isDatabaseMode()) {
                reviewRepository = new JdbcReviewRepository();
            } else {
                reviewRepository = new MockReviewRepository();
            }
        }
        return reviewRepository;
    }

    public static synchronized CouponRepository getCouponRepository() {
        if (couponRepository == null) {
            if (isDatabaseMode()) {
                couponRepository = new JdbcCouponRepository();
            } else {
                couponRepository = new MockCouponRepository();
            }
        }
        return couponRepository;
    }

    public static synchronized PaymentRepository getPaymentRepository() {
        if (paymentRepository == null) {
            if (isDatabaseMode()) {
                paymentRepository = new JdbcPaymentRepository();
            } else {
                paymentRepository = new MockPaymentRepository();
            }
        }
        return paymentRepository;
    }

    public static synchronized DeliveryRepository getDeliveryRepository() {
        if (deliveryRepository == null) {
            if (isDatabaseMode()) {
                deliveryRepository = new JdbcDeliveryRepository();
            } else {
                deliveryRepository = new MockDeliveryRepository();
            }
        }
        return deliveryRepository;
    }

    public static synchronized WalletRepository getWalletRepository() {
        if (walletRepository == null) {
            if (isDatabaseMode()) {
                walletRepository = new JdbcWalletRepository();
            } else {
                walletRepository = new MockWalletRepository();
            }
        }
        return walletRepository;
    }
    
    /**
     * Resets repository instances (useful if configuration changes dynamically during runtime).
     */
    public static synchronized void reset() {
        customerRepository = null;
        restaurantRepository = null;
        menuRepository = null;
        orderRepository = null;
        reviewRepository = null;
        couponRepository = null;
        paymentRepository = null;
        deliveryRepository = null;
        walletRepository = null;
    }
}

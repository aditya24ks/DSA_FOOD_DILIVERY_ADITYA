package repository;

import model.Delivery;
import model.DeliveryPartner;
import enums.DeliveryStatus;
import java.util.List;

/**
 * Repository interface for managing delivery routes, partner locations, and routing tasks.
 */
public interface DeliveryRepository {
    Delivery findByOrderId(int orderId);
    boolean save(Delivery delivery);
    boolean updatePosition(int deliveryId, double latitude, double longitude);
    boolean updateStatus(int deliveryId, DeliveryStatus status);
    List<DeliveryPartner> findAvailablePartners();
    boolean updatePartnerStatus(int partnerId, boolean isOnline);
    DeliveryPartner findPartnerById(int partnerId);
    List<Delivery> findHistoryByPartnerId(int partnerId);
}

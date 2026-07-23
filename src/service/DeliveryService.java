package service;

import enums.DeliveryStatus;
import model.Delivery;
import model.DeliveryPartner;
import model.Order;
import repository.DeliveryRepository;
import repository.RepositoryFactory;
import java.util.List;

/**
 * Service managing delivery operations and assignments.
 */
public class DeliveryService {
    private final DeliveryRepository deliveryRepo;

    public DeliveryService() {
        this.deliveryRepo = RepositoryFactory.getDeliveryRepository();
    }

    /**
     * Allocates an online delivery partner to an order and creates a delivery task.
     */
    public synchronized Delivery allocateDeliveryPartner(Order order) {
        List<DeliveryPartner> available = deliveryRepo.findAvailablePartners();
        if (available.isEmpty()) {
            System.err.println("No online delivery partners available to take order ID: " + order.getId());
            return null;
        }

        // Assign the first available partner
        DeliveryPartner partner = available.get(0);

        Delivery d = new Delivery(0, order.getId(), partner.getId(), partner.getName(), partner.getPhone(), partner.getLatitude(), partner.getLongitude());
        boolean saved = deliveryRepo.save(d);
        if (saved) {
            // Set partner offline/busy
            deliveryRepo.updatePartnerStatus(partner.getId(), false);
            return d;
        }
        return null;
    }

    public Delivery getDeliveryByOrder(int orderId) {
        return deliveryRepo.findByOrderId(orderId);
    }

    public boolean updatePartnerStatus(int partnerId, boolean isOnline) {
        return deliveryRepo.updatePartnerStatus(partnerId, isOnline);
    }

    public DeliveryPartner getPartner(int partnerId) {
        return deliveryRepo.findPartnerById(partnerId);
    }

    public boolean updatePosition(int deliveryId, double lat, double lon) {
        return deliveryRepo.updatePosition(deliveryId, lat, lon);
    }

    public boolean updateStatus(int deliveryId, DeliveryStatus status) {
        return deliveryRepo.updateStatus(deliveryId, status);
    }

    public List<DeliveryPartner> getOnlinePartners() {
        return deliveryRepo.findAvailablePartners();
    }

    public List<Delivery> getPartnerHistory(int partnerId) {
        return deliveryRepo.findHistoryByPartnerId(partnerId);
    }
}

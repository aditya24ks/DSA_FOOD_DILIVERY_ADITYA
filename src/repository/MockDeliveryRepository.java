package repository;

import model.Delivery;
import model.DeliveryPartner;
import enums.DeliveryStatus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mock implementation of DeliveryRepository.
 */
public class MockDeliveryRepository implements DeliveryRepository {
    private static final Map<Integer, Delivery> deliveries = new HashMap<>();
    private static final Map<Integer, DeliveryPartner> partners = new HashMap<>();
    private static int nextDeliveryId = 1;

    static {
        // Pre-populate delivery partners
        partners.put(4, new DeliveryPartner(4, "Rider Amit", "amit@rider.com", "7654321098", "rider123", "DL-3C-AB-1234"));
        partners.get(4).setOnline(true);
        partners.get(4).setLatitude(28.6139);
        partners.get(4).setLongitude(77.2090);

        partners.put(5, new DeliveryPartner(5, "Rider Suresh", "suresh@rider.com", "6543210987", "rider123", "DL-3C-CD-5678"));
        partners.get(5).setOnline(true);
        partners.get(5).setLatitude(28.6150);
        partners.get(5).setLongitude(77.2150);
    }

    @Override
    public Delivery findByOrderId(int orderId) {
        for (Delivery d : deliveries.values()) {
            if (d.getOrderId() == orderId) {
                return d;
            }
        }
        return null;
    }

    @Override
    public synchronized boolean save(Delivery delivery) {
        if (delivery == null) return false;
        if (delivery.getId() == 0) {
            delivery.setId(nextDeliveryId++);
        }
        deliveries.put(delivery.getId(), delivery);
        
        // Log inside partner history
        DeliveryPartner partner = partners.get(delivery.getDeliveryPartnerId());
        if (partner != null) {
            // Avoid duplicates
            partner.getDeliveryHistory().removeIf(d -> d.getId() == delivery.getId());
            partner.addDelivery(delivery);
        }
        return true;
    }

    @Override
    public synchronized boolean updatePosition(int deliveryId, double latitude, double longitude) {
        Delivery d = deliveries.get(deliveryId);
        if (d != null) {
            d.setCurrentLatitude(latitude);
            d.setCurrentLongitude(longitude);
            
            // Also update partner coordinates
            DeliveryPartner partner = partners.get(d.getDeliveryPartnerId());
            if (partner != null) {
                partner.setLatitude(latitude);
                partner.setLongitude(longitude);
            }
            return true;
        }
        return false;
    }

    @Override
    public synchronized boolean updateStatus(int deliveryId, DeliveryStatus status) {
        Delivery d = deliveries.get(deliveryId);
        if (d != null) {
            d.setStatus(status);
            if (status == DeliveryStatus.DELIVERED) {
                d.setDeliveredTime(java.time.LocalDateTime.now());
            }
            return true;
        }
        return false;
    }

    @Override
    public List<DeliveryPartner> findAvailablePartners() {
        List<DeliveryPartner> list = new ArrayList<>();
        for (DeliveryPartner partner : partners.values()) {
            if (partner.isOnline()) {
                list.add(partner);
            }
        }
        return list;
    }

    @Override
    public synchronized boolean updatePartnerStatus(int partnerId, boolean isOnline) {
        DeliveryPartner partner = partners.get(partnerId);
        if (partner != null) {
            partner.setOnline(isOnline);
            return true;
        }
        return false;
    }

    @Override
    public DeliveryPartner findPartnerById(int partnerId) {
        return partners.get(partnerId);
    }

    @Override
    public List<Delivery> findHistoryByPartnerId(int partnerId) {
        List<Delivery> list = new ArrayList<>();
        for (Delivery d : deliveries.values()) {
            if (d.getDeliveryPartnerId() == partnerId) {
                list.add(d);
            }
        }
        return list;
    }
}

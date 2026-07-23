package service;

import enums.NotificationType;
import model.Notification;
import model.Person;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Service managing user notifications and Observer Pattern subscription registries.
 */
public class NotificationService implements interfaces.NotificationService {
    private static final Map<Integer, List<Consumer<Notification>>> observers = new HashMap<>();

    @Override
    public void sendNotification(Person recipient, String title, String message, NotificationType type) {
        if (recipient == null) return;

        Notification notification = new Notification(0, recipient.getId(), title, message, type);
        System.out.println("Notification Sent to " + recipient.getName() + " [" + title + "]: " + message);

        // Notify active observers listening to this recipient
        List<Consumer<Notification>> list = observers.get(recipient.getId());
        if (list != null) {
            for (Consumer<Notification> obs : new ArrayList<>(list)) {
                try {
                    obs.accept(notification);
                } catch (Exception e) {
                    System.err.println("Error notifying observer: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void subscribe(Person recipient, Consumer<Notification> observer) {
        if (recipient == null || observer == null) return;
        observers.computeIfAbsent(recipient.getId(), k -> new ArrayList<>()).add(observer);
        System.out.println("Observer registered for user ID: " + recipient.getId());
    }

    @Override
    public void unsubscribe(Person recipient) {
        if (recipient == null) return;
        observers.remove(recipient.getId());
        System.out.println("Observers cleared for user ID: " + recipient.getId());
    }
}

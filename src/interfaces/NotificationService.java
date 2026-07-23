package interfaces;

import model.Notification;
import model.Person;
import enums.NotificationType;
import java.util.function.Consumer;

/**
 * Interface supporting notification dispatch and subscription (Observer Pattern).
 */
public interface NotificationService {
    /**
     * Sends a notification to a specific recipient.
     */
    void sendNotification(Person recipient, String title, String message, NotificationType type);

    /**
     * Subscribes a recipient to live notifications (Observer registration).
     */
    void subscribe(Person recipient, Consumer<Notification> observer);

    /**
     * Unsubscribes a recipient from live notifications.
     */
    void unsubscribe(Person recipient);
}
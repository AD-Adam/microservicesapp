package notification.consummer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    // This listens to the "emprunt-created" topic
    @KafkaListener(topics = "emprunt-created", groupId = "notification-group")
    public void consume(String message) {
        System.out.println("=================================================");
        System.out.println(">>> NOTIFICATION RECEIVED: Loan Event Detected!");
        System.out.println(">>> Message Content: " + message);
        System.out.println("=================================================");
    }
}
package com.org.emprunt.service;

import com.org.emprunt.DTO.EmpruntDetailsDTO;
import com.org.emprunt.entities.Emprunter;
// Make sure you import the Event class we created earlier

import com.org.emprunt.feign.BookClient;
import com.org.emprunt.feign.UserClient;
import com.org.emprunt.repositories.EmpruntRepository;
import org.springframework.kafka.core.KafkaTemplate; // <--- NEW IMPORT
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmpruntService {

    private final EmpruntRepository repo;
    private final UserClient userClient;
    private final BookClient bookClient;
    
    // NEW: Inject Kafka Template
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Updated Constructor to include KafkaTemplate
    public EmpruntService(EmpruntRepository repo, 
                          UserClient userClient, 
                          BookClient bookClient,
                          KafkaTemplate<String, Object> kafkaTemplate) {
        this.repo = repo;
        this.userClient = userClient;
        this.bookClient = bookClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Emprunter createEmprunt(Long userId, Long bookId) {

        // 1. Vérifier user existe (KEEPING YOUR LOGIC)
        userClient.getUser(userId);

        // 2. Vérifier book existe (KEEPING YOUR LOGIC)
        bookClient.getBook(bookId);

        // 3. Créer l’emprunt
        Emprunter b = new Emprunter();
        b.setUserId(userId);
        b.setBookId(bookId);
        
        // 4. Save to Database
        Emprunter savedEmprunt = repo.save(b);

        // --- NEW KAFKA PART STARTS HERE ---
        try {
           
             com.org.emprunt.event.EmpruntEvent event = new com.org.emprunt.event.EmpruntEvent(
                 savedEmprunt.getId(),
                 userId,
                 bookId,
                 "EMPRUNT_CREATED"
             );

            kafkaTemplate.send("emprunt-created", event);
            System.out.println(">>> EVENT SENT TO KAFKA: " + event);
            
        } catch (Exception e) {
            // Don't let Kafka failure stop the whole transaction
            System.err.println("Error sending to Kafka: " + e.getMessage());
        }
        // --- NEW KAFKA PART ENDS HERE ---

        return savedEmprunt;
    }

    // Keep this method exactly as it is
    public List<EmpruntDetailsDTO> getAllEmprunts() {
        return repo.findAll().stream().map(e -> {
            var user = userClient.getUser(e.getUserId());
            var book = bookClient.getBook(e.getBookId());

            return new EmpruntDetailsDTO(
                    e.getId(),
                    user.getName(),
                    book.getTitle(),
                    e.getEmpruntDate());
        }).collect(Collectors.toList());
    }
}
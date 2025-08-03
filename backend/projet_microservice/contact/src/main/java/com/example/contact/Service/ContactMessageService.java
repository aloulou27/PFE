package com.example.contact.Service;

import com.example.contact.Model.ContactMessage;
import com.example.contact.Repository.ContactMessageRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContactMessageService {

    private final ContactMessageRepository repository;
    private final EmailService emailService;

    public ContactMessage save(ContactMessage message) {
        ContactMessage saved = repository.save(message);

        try {
            String subject = "📩 Nouveau message de contact : " + message.getObjet();
            String content = "<strong>Nom:</strong> " + message.getNom() + "<br/>"
                    + "<strong>Email:</strong> " + message.getEmail() + "<br/>"
                    + "<strong>Téléphone:</strong> " + message.getTelephone() + "<br/>"
                    + "<strong>Message:</strong><br/>" + message.getMessage();

            emailService.sendContactEmail("alimars471@gmail.com", subject, content);

        } catch (MessagingException e) {
            System.err.println("Erreur lors de l'envoi de l'email : " + e.getMessage());
        }

        return saved;
    }
}


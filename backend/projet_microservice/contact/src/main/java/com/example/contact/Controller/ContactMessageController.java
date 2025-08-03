package com.example.contact.Controller;

import com.example.contact.Model.ContactMessage;
import com.example.contact.Service.ContactMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
public class ContactMessageController {

    private final ContactMessageService service;

    @PostMapping("/envoyer")
    public ResponseEntity<ContactMessage> envoyer(@RequestBody ContactMessage message) {
        ContactMessage saved = service.save(message);
        return ResponseEntity.ok(saved);
    }
}

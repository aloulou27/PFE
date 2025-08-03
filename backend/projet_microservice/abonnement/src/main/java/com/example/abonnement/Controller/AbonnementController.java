package com.example.abonnement.Controller;

import com.example.abonnement.Dto.AbonnementDetailsResponse;
import com.example.abonnement.Dto.AbonnementRequest;
import com.example.abonnement.Model.Abonnement;
import com.example.abonnement.Service.AbonnementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/abonnements")
public class AbonnementController {

    @Autowired
    private AbonnementService abonnementService;

    @PostMapping
    public ResponseEntity<Abonnement> create(@RequestBody Abonnement abonnement) {
        return ResponseEntity.ok(abonnementService.save(abonnement));
    }

    @GetMapping("/utilisateur/{id}")
    public ResponseEntity<List<Abonnement>> getByUtilisateur(@PathVariable String id) {
        return ResponseEntity.ok(abonnementService.getByUtilisateur(id));
    }


    @GetMapping
    public ResponseEntity<List<Abonnement>> getAll() {
        return ResponseEntity.ok(abonnementService.getAll());
    }


    @PostMapping("/create")
    public ResponseEntity<Abonnement> createAbonnement(@RequestBody AbonnementRequest request) {
        return ResponseEntity.ok(abonnementService.createAbonnement(request));
    }
    @GetMapping("/utilisateur/{id}/details")
    public ResponseEntity<AbonnementDetailsResponse> getDetails(@PathVariable String id) {
        return ResponseEntity.ok(abonnementService.getAbonnementDetails(id));
    }


}

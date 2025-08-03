package com.ali.equipe.Controller;


import com.ali.equipe.Model.Equipe;
import com.ali.equipe.Model.Joueur;
import com.ali.equipe.Service.EquipeService;
import com.ali.equipe.Service.ImageStorageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
@RestController
@RequestMapping("/api/equipes")
public class EquipeController {

    @Autowired
    private EquipeService equipeService;

    @Autowired
    private ImageStorageService imageStorageService;
    @Autowired
    private ObjectMapper objectMapper; // pour convertir JSON en Java


    @PreAuthorize("hasRole('membre')")
    @PostMapping(value = "/create/{userId}", consumes = {"multipart/form-data"})
    public ResponseEntity<Equipe> createEquipe(
            @PathVariable String userId,
            @RequestPart("equipe") String equipeJson, // ← JSON brut en string
            @RequestPart("logo") MultipartFile logo,
            @RequestPart("maillotDomicile") MultipartFile maillotDomicile,
            @RequestPart("maillotExterieur") MultipartFile maillotExterieur
    ) throws Exception {

        // Convertir JSON en objet Equipe
        Equipe equipe = objectMapper.readValue(equipeJson, Equipe.class);

        // Stocker les images et ajouter les URLs dans l'objet
        equipe.setLogoUrl(imageStorageService.saveImage(logo));
        equipe.setMaillotDomicileUrl(imageStorageService.saveImage(maillotDomicile));
        equipe.setMaillotExterieurUrl(imageStorageService.saveImage(maillotExterieur));

        // Sauvegarder en base
        Equipe savedEquipe = equipeService.createEquipe(userId, equipe);
        return ResponseEntity.ok(savedEquipe);
    }


    @PutMapping("/{equipeId}/joueurs/{joueurId}")
    public ResponseEntity<Void> modifierJoueur(
            @PathVariable Long equipeId,
            @PathVariable Long joueurId,
            @RequestBody Joueur joueurModifie) {

        equipeService.modifierJoueurDansEquipe(equipeId, joueurId, joueurModifie);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @DeleteMapping("/{equipeId}/joueurs/{joueurId}")
    public ResponseEntity<Void> supprimerJoueur(
            @PathVariable Long equipeId,
            @PathVariable Long joueurId) {

        equipeService.supprimerJoueurDeEquipe(equipeId, joueurId);
        return ResponseEntity.noContent().build(); // 204 No Content
    }


    @PreAuthorize("hasRole('membre')") // 👈 seul les membres peuvent créer une équipe
    @PostMapping("/{equipeId}/add-member/{userId}")
    public void addUserToEquipe(@PathVariable Long equipeId, @PathVariable String userId) {
        equipeService.addUserToEquipe(equipeId, userId);
    }

    @PreAuthorize("hasRole('membre')") // 👈 seul les membres peuvent créer une équipe
    @GetMapping("/created-by/{userId}")
    public List<Equipe> getEquipesByUser(@PathVariable String userId) {
        return equipeService.getEquipesByUser(userId);
    }

    @PreAuthorize("hasRole('membre')")
    @DeleteMapping("/delete/{equipeId}")
    public ResponseEntity<Void> deleteEquipe(@PathVariable Long equipeId) {
        equipeService.deleteEquipe(equipeId);
        return ResponseEntity.noContent().build(); // 204
    }

    @PreAuthorize("hasRole('membre')")
    @PutMapping("/update/{equipeId}")
    public ResponseEntity<Equipe> updateEquipe(
            @PathVariable Long equipeId,
            @RequestBody Equipe modifications
    ) {
        Equipe updated = equipeService.updateEquipe(equipeId, modifications);
        return ResponseEntity.ok(updated);
    }


}


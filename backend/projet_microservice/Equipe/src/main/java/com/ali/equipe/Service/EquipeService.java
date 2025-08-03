package com.ali.equipe.Service;


import com.ali.equipe.Client.UtilisateurClient;
import com.ali.equipe.Dto.UtilisateurResponse;
import com.ali.equipe.Model.Equipe;
import com.ali.equipe.Model.Joueur;
import com.ali.equipe.Model.UtilisateurEquipe;
import com.ali.equipe.Repository.EquipeRepository;
import com.ali.equipe.Repository.UtilisateurEquipeRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EquipeService {

    @Autowired
    private EquipeRepository equipeRepository;

    @Autowired
    private UtilisateurEquipeRepository utilisateurEquipeRepository;

    @Autowired
    private UtilisateurClient utilisateurClient;

public Equipe createEquipe(String userId, Equipe equipe) {
    // Associer chaque joueur à l'équipe (relation bidirectionnelle)
    if (equipe.getJoueurs() != null) {
        for (var joueur : equipe.getJoueurs()) {
            joueur.setEquipe(equipe);
        }
    }

    // Sauvegarder l'équipe (avec les joueurs grâce au cascade = CascadeType.ALL)
    Equipe savedEquipe = equipeRepository.save(equipe);

    // Ajouter l'utilisateur créateur
    UtilisateurEquipe lien = new UtilisateurEquipe(savedEquipe, userId);
    utilisateurEquipeRepository.save(lien);

    return savedEquipe;
}


    public void addUserToEquipe(Long equipeId, String userId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new RuntimeException("Equipe not found"));
        UtilisateurEquipe utilisateurEquipe = new UtilisateurEquipe(equipe, userId);
        utilisateurEquipeRepository.save(utilisateurEquipe);
    }

    public List<Equipe> getEquipesByUser(String userId) {
        List<UtilisateurEquipe> liens = utilisateurEquipeRepository.findByIdUtilisateur(userId);
        return liens.stream()
                .map(UtilisateurEquipe::getEquipe)
                .collect(Collectors.toList());
    }

    public void removeUserFromEquipe(Long equipeId, String userId) {
        UtilisateurEquipe utilisateurEquipe = utilisateurEquipeRepository.findByEquipeIdAndIdUtilisateur(equipeId, userId);
        if (utilisateurEquipe != null) {
            utilisateurEquipeRepository.delete(utilisateurEquipe);
        }
    }


    @Transactional
    public void modifierJoueurDansEquipe(Long equipeId, Long joueurId, Joueur modifications) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new RuntimeException("Equipe introuvable"));

        Joueur joueur = equipe.getJoueurs().stream()
                .filter(j -> j.getId().equals(joueurId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Joueur introuvable dans l'équipe"));

        // Appliquer les modifications sur ce joueur
        joueur.setNom(modifications.getNom());
        joueur.setPrenom(modifications.getPrenom());
        joueur.setDateNaissance(modifications.getDateNaissance());
        joueur.setPosition(modifications.getPosition());

        // Pas besoin de toucher la liste, juste sauvegarder l'équipe (ou le joueur selon cascade)
        equipeRepository.save(equipe);
    }

    @Transactional
    public void supprimerJoueurDeEquipe(Long equipeId, Long joueurId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new RuntimeException("Equipe introuvable"));

        // Trouver le joueur dans la liste
        Joueur joueurASupprimer = equipe.getJoueurs().stream()
                .filter(j -> j.getId().equals(joueurId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Joueur introuvable dans l'équipe"));

        // Supprimer le joueur de la liste
        equipe.getJoueurs().remove(joueurASupprimer);

        // En fonction de ta configuration JPA, tu peux aussi explicitement supprimer le joueur via repository (optionnel)
        // joueurRepository.delete(joueurASupprimer);

        // Sauvegarder l'équipe (cascade devrait gérer la suppression du joueur)
        equipeRepository.save(equipe);
    }


    @Transactional
    public void deleteEquipe(Long equipeId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new RuntimeException("Équipe introuvable"));

        utilisateurEquipeRepository.deleteByEquipeId(equipeId);

        if (equipe.getMatchsLocaux() != null) {
            equipe.getMatchsLocaux().clear();
        }
        if (equipe.getMatchsVisiteurs() != null) {
            equipe.getMatchsVisiteurs().clear();
        }
        if (equipe.getJoueurs() != null) {
            equipe.getJoueurs().clear();
        }

        equipeRepository.save(equipe); // pour que le clear() soit persisté
        equipeRepository.delete(equipe);
    }



    @Transactional
    public Equipe updateEquipe(Long equipeId, Equipe modifications) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new RuntimeException("Équipe introuvable"));

        equipe.setNom(modifications.getNom());
        equipe.setCategorie(modifications.getCategorie());
        equipe.setDateCreation(modifications.getDateCreation());

        // Ne pas modifier les joueurs ici, sauf si tu veux gérer ça aussi

        return equipeRepository.save(equipe);
    }



}

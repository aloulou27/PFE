package com.example.abonnement.Service;

import com.example.abonnement.Dto.AbonnementDetailsResponse;
import com.example.abonnement.Dto.AbonnementRequest;
import com.example.abonnement.Model.Abonnement;
import com.example.abonnement.Model.Offre;
import com.example.abonnement.Repository.AbonnementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.abonnement.Exception.BusinessException;


import java.time.LocalDate;
import java.util.List;

@Service
public class AbonnementService {

    @Autowired
    private AbonnementRepository abonnementRepository;
    @Autowired
    private OffreService offreService;


    public Abonnement save(Abonnement abonnement) {
        return abonnementRepository.save(abonnement);
    }

    public List<Abonnement> getByUtilisateur(String idUtilisateur) {
        return abonnementRepository.findByIdUtilisateur(idUtilisateur);
    }


    public List<Abonnement> getAll() {
        return abonnementRepository.findAll();
    }


    public Abonnement createAbonnement(AbonnementRequest request) {
        Offre offre = offreService.findById(request.getIdOffre());
        if (offre == null) {
            throw new RuntimeException("Offre non trouvée");
        }

        List<Abonnement> existing = abonnementRepository.findByIdUtilisateur(request.getIdUtilisateur());
        Abonnement abonnement;

        if (!existing.isEmpty()) {
            if (offre.getNomOffre().equalsIgnoreCase("Trail version")) {
                throw new BusinessException("Impossible de renouveler l'offre d'essai Trail version");
            }

            abonnement = existing.get(0); // 1 seul abonnement autorisé

            abonnement.setTypeAbonnement("RENOUVELLEMENT");
            abonnement.setIdOffre(request.getIdOffre()); // ✅ Mise à jour de l'offre sélectionnée
            abonnement.setDateFin(abonnement.getDateFin().plusDays(offre.getDuree()));

        } else {
            abonnement = Abonnement.builder()
                    .idUtilisateur(request.getIdUtilisateur())
                    .idOffre(request.getIdOffre())
                    .typeAbonnement(request.getTypeAbonnement())
                    .dateDebut(LocalDate.now())
                    .dateFin(LocalDate.now().plusDays(offre.getDuree()))
                    .build();
        }

        return abonnementRepository.save(abonnement);
    }

    public AbonnementDetailsResponse getAbonnementDetails(String idUtilisateur) {
        List<Abonnement> abonnements = abonnementRepository.findByIdUtilisateur(idUtilisateur);
        if (abonnements.isEmpty()) {
            throw new BusinessException("Aucun abonnement trouvé pour cet utilisateur");
        }

        Abonnement abonnement = abonnements.get(0); // On suppose 1 seul abonnement actif
        Offre offre = offreService.findById(abonnement.getIdOffre());

        return AbonnementDetailsResponse.builder()
                .typeAbonnement(abonnement.getTypeAbonnement())
                .dateDebut(abonnement.getDateDebut())
                .dateFin(abonnement.getDateFin())
                .offre(offre)
                .build();
    }

}


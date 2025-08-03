package com.example.abonnement.Dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AbonnementRequest {
    private Long idOffre;
    private String idUtilisateur;
    private String typeAbonnement; // PREMIER_ABONNEMENT ou RENOUVELLEMENT
}


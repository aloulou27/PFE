package com.example.abonnement.Dto;


import com.example.abonnement.Model.Offre;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AbonnementDetailsResponse {
    private String typeAbonnement;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Offre offre;
}


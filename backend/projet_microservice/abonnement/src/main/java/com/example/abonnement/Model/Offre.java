package com.example.abonnement.Model;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Offre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomOffre;

    private Double prix;

    private Integer duree; // en jours ou mois, selon ton besoin

    private String caracteristique;
}


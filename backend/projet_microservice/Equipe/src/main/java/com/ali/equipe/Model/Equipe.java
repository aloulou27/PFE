package com.ali.equipe.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Equipe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private Date dateCreation;
    private String categorie;

    @OneToMany(mappedBy = "equipe", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore  // 🔁 Évite les boucles infinies (un joueur a une équipe qui a des joueurs...)
    private List<Joueur> joueurs;

    @OneToMany(mappedBy = "equipeLocale", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore  // 🔁 Évite boucle match → équipe → matchs → ...
    private List<Match> matchsLocaux;

    @OneToMany(mappedBy = "equipeVisiteur", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Match> matchsVisiteurs;

    private String createdBy;

    // ✅ URLs utiles pour le frontend
    private String logoUrl;
    private String maillotDomicileUrl;
    private String maillotExterieurUrl;
}

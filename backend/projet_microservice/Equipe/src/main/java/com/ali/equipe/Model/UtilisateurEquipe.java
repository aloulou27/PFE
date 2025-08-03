package com.ali.equipe.Model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class UtilisateurEquipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String idUtilisateur; // UUID venant de Keycloak

    @ManyToOne
    private Equipe equipe;

    // Constructeurs, getters, setters
    public UtilisateurEquipe(Equipe equipe, String idUtilisateur) {
        this.equipe = equipe;
        this.idUtilisateur = idUtilisateur;
    }

}


package com.ali.equipe.Model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Joueur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String prenom;
    private String nom;
    private Date dateNaissance;

    @Enumerated(EnumType.STRING)
    private Position position;

    @ManyToOne
    @JsonBackReference(value = "equipe-joueurs")
    private Equipe equipe;

}

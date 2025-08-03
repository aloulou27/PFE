package com.ali.equipe.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class TableauBordMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String lienTableauBord;

    @Temporal(TemporalType.TIMESTAMP)
    private Date dateCreation;

    @OneToOne
    @JoinColumn(name = "match_id")
    private Match match;

    // Getters and Setters
}

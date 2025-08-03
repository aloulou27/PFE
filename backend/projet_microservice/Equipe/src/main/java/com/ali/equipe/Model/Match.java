package com.ali.equipe.Model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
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
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "equipe_locale_id")
    private Equipe equipeLocale;

    @ManyToOne
    @JoinColumn(name = "equipe_visiteur_id")
    private Equipe equipeVisiteur;



    @Temporal(TemporalType.TIMESTAMP)
    private Date dateMatch;

    @Enumerated(EnumType.STRING)
    private StatutMatch statut;

    private String urlStream;

    @OneToOne(mappedBy = "match", cascade = CascadeType.ALL)
    private TableauBordMatch tableauBord;

    private String createdBy; // <- ici

    @Enumerated(EnumType.STRING)
    private MatchLocation matchLocation;

    @Transient // ← n'est pas enregistré en base si tu veux juste le passer côté frontend
    private String analysisUrl;

    public String getAnalysisUrl() {
        return analysisUrl;
    }

    public void setAnalysisUrl(String analysisUrl) {
        this.analysisUrl = analysisUrl;
    }

    @Column(unique = true)
    private String topic;


}

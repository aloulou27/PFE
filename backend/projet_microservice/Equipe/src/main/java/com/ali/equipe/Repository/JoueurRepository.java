package com.ali.equipe.Repository;

import com.ali.equipe.Model.Joueur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JoueurRepository extends JpaRepository<Joueur, Long> {}
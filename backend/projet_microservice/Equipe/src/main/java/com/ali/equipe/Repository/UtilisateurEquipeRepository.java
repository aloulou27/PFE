package com.ali.equipe.Repository;

import com.ali.equipe.Model.UtilisateurEquipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UtilisateurEquipeRepository extends JpaRepository<UtilisateurEquipe, Long> {
    List<UtilisateurEquipe> findByEquipeId(Long equipeId);

    UtilisateurEquipe findByEquipeIdAndIdUtilisateur(Long equipeId, String idUtilisateur);

    List<UtilisateurEquipe> findByIdUtilisateur(String idUtilisateur);
    void deleteByEquipeId(Long equipeId);

}

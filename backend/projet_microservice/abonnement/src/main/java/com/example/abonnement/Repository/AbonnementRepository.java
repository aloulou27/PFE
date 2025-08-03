package com.example.abonnement.Repository;

import com.example.abonnement.Model.Abonnement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AbonnementRepository extends JpaRepository<Abonnement, Long> {
    List<Abonnement> findByIdUtilisateur(String idUtilisateur);
}

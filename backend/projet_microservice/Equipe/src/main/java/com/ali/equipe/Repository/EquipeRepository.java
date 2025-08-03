package com.ali.equipe.Repository;


import com.ali.equipe.Model.Equipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipeRepository extends JpaRepository<Equipe, Long> {

    List<Equipe> findByCreatedBy(String createdBy);


}

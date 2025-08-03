package com.example.abonnement.Service;



import com.example.abonnement.Model.Offre;
import com.example.abonnement.Repository.OffreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OffreService {

    @Autowired
    private OffreRepository offreRepository;

    public Offre save(Offre offre) {
        return offreRepository.save(offre);
    }

    public List<Offre> findAll() {
        return offreRepository.findAll();
    }

    public Offre findById(Long id) {
        return offreRepository.findById(id).orElse(null);
    }

    public void delete(Long id) {
        offreRepository.deleteById(id);
    }
}


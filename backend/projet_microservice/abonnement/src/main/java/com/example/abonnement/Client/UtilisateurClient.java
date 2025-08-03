package com.example.abonnement.Client;


import com.example.abonnement.Dto.UtilisateurResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "service-utilisateur", url = "http://localhost:8081/auth")
public interface UtilisateurClient {

    @GetMapping("/users/{id}")
    UtilisateurResponse getUtilisateurById(@PathVariable("id") String id);
}
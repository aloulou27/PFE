package com.example.abonnement.Dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UtilisateurResponse {
    private String userName;
    private String firstName;
    private String lastName;
    private String email;
    private String image;
    private String adresse;
    private String sex;
    private Integer phone;
    private Boolean verified;
}
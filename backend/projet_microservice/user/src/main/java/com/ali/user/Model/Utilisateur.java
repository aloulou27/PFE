package com.ali.user.Model;


import lombok.Getter;
import lombok.Setter;




    public record Utilisateur(String username,String password,String firstName, String lastName ,String telephone,
                              String sexe ,String imageUrl) {
    }



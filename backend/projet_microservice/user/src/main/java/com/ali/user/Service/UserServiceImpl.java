package com.ali.user.Service;



import com.ali.user.Model.Utilisateur;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;



@Service
@RequiredArgsConstructor
@Slf4j

public class UserServiceImpl  implements Userservice    {


    @Value("${app.keycloak.realm}")
    private String realm;
    private final Keycloak keycloak;


    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(); // Encoder pour la validation des mots de passe

    @Override
    public void createUser(Utilisateur newUserRecord) {
        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setEnabled(true);
        userRepresentation.setFirstName(newUserRecord.firstName());
        userRepresentation.setLastName(newUserRecord.lastName());
        userRepresentation.setUsername(newUserRecord.username());
        userRepresentation.setEmail(newUserRecord.username());
        userRepresentation.setEmailVerified(false);

        CredentialRepresentation credentialRepresentation = new CredentialRepresentation();
        credentialRepresentation.setValue(newUserRecord.password());
        credentialRepresentation.setType(CredentialRepresentation.PASSWORD);
        credentialRepresentation.setTemporary(false); // mot de passe permanent

        userRepresentation.setCredentials(List.of(credentialRepresentation));

        // 🔥 Ajouter les attributs personnalisés ici :
        Map<String, List<String>> attributes = new HashMap<>();
        if (newUserRecord.sexe() != null) {
            attributes.put("sexe", List.of(newUserRecord.sexe()));
        }
        if (newUserRecord.telephone() != null) {
            attributes.put("telephone", List.of(newUserRecord.telephone()));
        }
        if (newUserRecord.imageUrl() != null) {
            attributes.put("imageUrl", List.of(newUserRecord.imageUrl()));
        }
        userRepresentation.setAttributes(attributes);


        UsersResource usersResource = getUsersResource();
        Response response = usersResource.create(userRepresentation);

        log.info("Status Code " + response.getStatus());

        if (!Objects.equals(201, response.getStatus())) {
            throw new RuntimeException("Status code " + response.getStatus());
        }

        log.info("New user has been created");

        List<UserRepresentation> userRepresentations = usersResource.searchByUsername(newUserRecord.username(), true);
        UserRepresentation userRepresentation1 = userRepresentations.get(0);
        sendVerificationEmail(userRepresentation1.getId());
    }

    @Override
    public void sendVerificationEmail(String userId) {

        UsersResource usersResource = getUsersResource();
        usersResource.get(userId).sendVerifyEmail();

    }

    @Override
    public void deleteUser(String userId) {
        UsersResource usersResource = getUsersResource();
        usersResource.delete(userId);
    }

    @Override
    public void forgotPassword(String username) {

        UsersResource usersResource = getUsersResource();
        List<UserRepresentation> userRepresentations = usersResource.searchByUsername(username, true);
        UserRepresentation userRepresentation1 = userRepresentations.get(0);
        UserResource userResource = usersResource.get(userRepresentation1.getId());
        userResource.executeActionsEmail(List.of("UPDATE_PASSWORD"));


    }

    @Override
    public UserResource getUser(String userId) {
        UsersResource usersResource = getUsersResource();
        return usersResource.get(userId);
    }




    @Override
    public List<RoleRepresentation> getUserRoles(String userId) {


        return getUser(userId).roles().realmLevel().listAll();
    }



//    @Override
//    public List<GroupRepresentation> getUserGroups(String userId) {
//
//
//        return getUser(userId).groups();
//    }

    private UsersResource getUsersResource(){

        return keycloak.realm(realm).users();
    }


    public void updateUser(String userId, Utilisateur updatedUser) {
        UsersResource usersResource = getUsersResource();
        UserResource userResource = usersResource.get(userId);
        UserRepresentation user = userResource.toRepresentation();

        // Mise à jour des infos de base
        user.setFirstName(updatedUser.firstName());
        user.setLastName(updatedUser.lastName());
        user.setEmail(updatedUser.username()); // peut aussi servir comme email
        user.setUsername(updatedUser.username());

        // Mise à jour des attributs personnalisés
        Map<String, List<String>> attributes = user.getAttributes() != null ? user.getAttributes() : new HashMap<>();
        attributes.put("telephone", List.of(updatedUser.telephone()));
        attributes.put("sexe", List.of(updatedUser.sexe()));
        user.setAttributes(attributes);

        userResource.update(user);
    }

    @Override
    public void updateUserAttributes(String userId, Map<String, String> updatedAttributes) {
        UserResource userResource = getUsersResource().get(userId);
        UserRepresentation user = userResource.toRepresentation();

        Map<String, List<String>> currentAttributes = user.getAttributes();
        if (currentAttributes == null) {
            currentAttributes = new HashMap<>();
        }

        Map<String, List<String>> finalCurrentAttributes = currentAttributes;

        updatedAttributes.forEach((key, value) -> {
            finalCurrentAttributes.put(key, List.of(value));
        });

        user.setAttributes(finalCurrentAttributes);
        userResource.update(user);
    }


    public void updatePassword(String userId, String newPassword) {
        UsersResource usersResource = getUsersResource();
        UserResource userResource = usersResource.get(userId);

        CredentialRepresentation newCredential = new CredentialRepresentation();
        newCredential.setType(CredentialRepresentation.PASSWORD);
        newCredential.setValue(newPassword);
        newCredential.setTemporary(false); // false = mot de passe permanent

        userResource.resetPassword(newCredential);
    }



}

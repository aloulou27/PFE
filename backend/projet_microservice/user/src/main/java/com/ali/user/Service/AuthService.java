//package com.ali.user.Service;
//
//import com.ali.user.Config.Credentials;
//import com.ali.user.Config.KeycloakConfig;
//import com.ali.user.Model.*;
//import jakarta.ws.rs.core.Response;
//import org.keycloak.OAuth2Constants;
//import org.keycloak.admin.client.CreatedResponseUtil;
//import org.keycloak.admin.client.Keycloak;
//import org.keycloak.admin.client.KeycloakBuilder;
//import org.keycloak.admin.client.resource.RealmResource;
//import org.keycloak.admin.client.resource.UserResource;
//import org.keycloak.admin.client.resource.UsersResource;
//import org.keycloak.representations.AccessTokenResponse;
//import org.keycloak.representations.idm.CredentialRepresentation;
//import org.keycloak.representations.idm.UserRepresentation;
//import org.keycloak.representations.idm.UserSessionRepresentation;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.PropertySource;
//import org.springframework.http.*;
//import org.springframework.stereotype.Service;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import org.springframework.web.client.RestTemplate;
//import org.keycloak.admin.client.resource.RealmResource;
//import org.keycloak.representations.idm.RoleRepresentation;
//
//
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//
//
//@Service
//@PropertySource("classpath:application.yaml")
//public class AuthService {
//    private final RestTemplate restTemplate;
//
//
//    @Autowired
//    AuthService(RestTemplate restTemplate) {
//        this.restTemplate = restTemplate;
//    }
//    @Value("${spring.security.oauth2.client.registration.ouath2-client-credentials.client-id}")
//    private String clientId;
//    @Value("${spring.security.oauth2.client.registration.ouath2-client-credentials.authorization-grant-type}")
//    private String grantType;
//    @Value("${spring.security.oauth2.client.registration.ouath2-client-credentials.client-secret}")
//    private String clientSecret;
//
//    public ResponseEntity<LoginResponse> login(LoginRequest loginrequest) {
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
//        map.add("client_id", clientId);
//        map.add("client_secret",clientSecret);
//        map.add("grant_type", grantType);
//        map.add("username", loginrequest.getUsername());
//        map.add("password", loginrequest.getPassword());
//
//        HttpEntity<MultiValueMap<String, String>> httpEntity = new HttpEntity<>(map, headers);
//        LoginResponse response =  restTemplate.postForObject("http://localhost:8080/realms/CogniCrafters/protocol/openid-connect/token", httpEntity, LoginResponse.class);
//        return new ResponseEntity<>(response, HttpStatus.OK);
//    }
//
//    public boolean logoutUser(String userId) {
//        try {
//            KeycloakConfig.getKeycloakInstance().realm("CogniCrafters").users().get(userId).logout();
//            return true;
//        } catch (Exception e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
//    public void signup(User user) {
//        CredentialRepresentation credential = Credentials.createPasswordCredentials(user.getPassword());
//
//        UserRepresentation userRep = new UserRepresentation();
//        userRep.setUsername(user.getUserName());
//        userRep.setFirstName(user.getFirstName());
//        userRep.setLastName(user.getLastName());
//        userRep.setEmail(user.getEmail());
//        userRep.setEmailVerified(false);
//        userRep.setCredentials(Collections.singletonList(credential));
//        userRep.setEnabled(true);
//
//        // Ajout des attributs personnalisés
//        Map<String, List<String>> attributes = new HashMap<>();
//        attributes.put("image", Collections.singletonList(user.getImage()));
//        attributes.put("adresse", Collections.singletonList(user.getAdresse()));
//        attributes.put("sex", Collections.singletonList(user.getSex().toString()));
//        attributes.put("phone", Collections.singletonList(String.valueOf(user.getPhone())));
//        attributes.put("verified", Collections.singletonList(String.valueOf(user.getVerified())));
//        userRep.setAttributes(attributes);
//
//        UsersResource usersResource = KeycloakConfig.getUsersResource();
//        Response response = usersResource.create(userRep);
//
//        if (response.getStatus() == Response.Status.CREATED.getStatusCode()) {
//            String userId = CreatedResponseUtil.getCreatedId(response);
//            System.out.println("✅ User created successfully. ID: " + userId);
//
//            // Envoi de l’email de vérification
//            sendVerificationEmail(userId);
//
//            // Attribution du rôle
//            RealmResource realmResource = KeycloakConfig.getKeycloakInstance().realm(KeycloakConfig.realm);
//            RoleRepresentation role = realmResource.roles()
//                    .get(user.getRole().toUpperCase()) // Assure-toi que les rôles existent dans Keycloak
//                    .toRepresentation();
//
//            realmResource.users()
//                    .get(userId)
//                    .roles()
//                    .realmLevel()
//                    .add(Collections.singletonList(role));
//
//        } else {
//            System.out.println("❌ Failed to create user. Status: " + response.getStatus());
//            System.out.println("Error: " + response.readEntity(String.class));
//        }
//
//        response.close();
//    }
//
//    public void sendVerificationEmail(String userId) {
//        UsersResource usersResource = KeycloakConfig.getUsersResource();
//        try {
//            usersResource.get(userId).sendVerifyEmail();
//            System.out.println("Verification email sent successfully.");
//        } catch (Exception e) {
//            System.err.println("Failed to send verification email: " + e.getMessage());
//        }
//    }
//    public boolean isEmailVerified(String username) {
//        UsersResource usersResource = KeycloakConfig.getUsersResource();
//        List<UserRepresentation> users = usersResource.search(username, true);
//
//        if (!users.isEmpty()) {
//            UserRepresentation user = users.get(0);
//            return user.isEmailVerified();
//        }
//
//        return false;
//    }
//
//    public void updateUser(String userId, User user) {
//        UsersResource usersResource = KeycloakConfig.getUsersResource();
//        UserResource userResource = usersResource.get(userId);
//
//        UserRepresentation userRepresentation = userResource.toRepresentation();
//        userRepresentation.setFirstName(user.getFirstName());
//        userRepresentation.setLastName(user.getLastName());
//        userRepresentation.setEmail(user.getEmail());
//
//        // Mise à jour des attributs
//        Map<String, List<String>> updatedAttributes = new HashMap<>();
//        updatedAttributes.put("image", Collections.singletonList(user.getImage()));
//        updatedAttributes.put("adresse", Collections.singletonList(user.getAdresse()));
//        updatedAttributes.put("sex", Collections.singletonList(user.getSex().toString()));
//        updatedAttributes.put("phone", Collections.singletonList(String.valueOf(user.getPhone())));
//        updatedAttributes.put("verified", Collections.singletonList(String.valueOf(user.getVerified())));
//        userRepresentation.setAttributes(updatedAttributes);
//        userResource.update(userRepresentation);
//        System.out.println("User updated successfully");
//    }
//    public void updateUserRole(String userId, String role) {
//        UsersResource usersResource = KeycloakConfig.getUsersResource();
//        UserResource userResource = usersResource.get(userId);
//
//        UserRepresentation userRepresentation = userResource.toRepresentation();
//
//        // Ajout de l'attribut de rôle
//        Map<String, List<String>> attributes = userRepresentation.getAttributes();
//        attributes.put("role", Collections.singletonList(role));
//        userRepresentation.setAttributes(attributes);
//
//        userResource.update(userRepresentation);
//        System.out.println("User role updated successfully");
//    }
//
//    public void updateUserWithEmail(String email, User user) {
//        UsersResource usersResource = KeycloakConfig.getUsersResource();
//        List<UserRepresentation> userRepresentations = usersResource.search(email, true);
//
//        if (userRepresentations.isEmpty()) {
//            System.out.println("User not found with email: " + email);
//            return;
//        }
//        UserRepresentation userRepresentation = userRepresentations.get(0);
//        String userId = userRepresentation.getId();
//        UserResource userResource = usersResource.get(userId);
//        userRepresentation.setFirstName(user.getFirstName());
//        userRepresentation.setLastName(user.getLastName());
//        userRepresentation.setEmail(user.getEmail());
//        Map<String, List<String>> updatedAttributes = new HashMap<>();
//        updatedAttributes.put("image", Collections.singletonList(user.getImage()));
//        updatedAttributes.put("adresse", Collections.singletonList(user.getAdresse()));
//        updatedAttributes.put("sex", Collections.singletonList(user.getSex().toString()));
//        updatedAttributes.put("phone", Collections.singletonList(String.valueOf(user.getPhone())));
//        updatedAttributes.put("verified", Collections.singletonList(String.valueOf(user.getVerified())));
//
//        userRepresentation.setAttributes(updatedAttributes);
//
//        userResource.update(userRepresentation);
//        System.out.println("User updated successfully with email: " + email);
//    }
//
//
//
//    public boolean deleteUser(String userId) {
//        try {
//            KeycloakConfig.getKeycloakInstance().realm("CogniCrafters").users().delete(userId);
//            return true;
//        } catch (Exception e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
//    public List<UserRepresentation> getAllUsers(String realmName) {
//        Keycloak keycloak=KeycloakConfig.getKeycloakInstance();
//        UsersResource usersResource = keycloak.realm(realmName).users();
//        return usersResource.list();
//    }
//
//    public List<UserRepresentation> getAllUsersWithRole(String realmName, String roleName) {
//        Keycloak keycloak = KeycloakConfig.getKeycloakInstance();
//        UsersResource usersResource = keycloak.realm(realmName).users();
//        List<UserRepresentation> allUsers = usersResource.list();
//        List<UserRepresentation> usersWithRole = allUsers.stream()
//                .filter(user -> hasRole(user, roleName))
//                .collect(Collectors.toList());
//        return usersWithRole;
//    }
//
//    public List<UserRepresentation> getAssociations(String realmName, String roleName) {
//        Keycloak keycloak = KeycloakConfig.getKeycloakInstance();
//        UsersResource usersResource = keycloak.realm(realmName).users();
//        List<UserRepresentation> allUsers = usersResource.list();
//        List<UserRepresentation> usersWithRole = allUsers.stream()
//                .filter(user -> hasRole(user, roleName))
//                .collect(Collectors.toList());
//        return usersWithRole;
//    }
//
//    public List<UserRepresentation> getClients(String realmName, String roleName) {
//        Keycloak keycloak = KeycloakConfig.getKeycloakInstance();
//        UsersResource usersResource = keycloak.realm(realmName).users();
//        List<UserRepresentation> allUsers = usersResource.list();
//        List<UserRepresentation> usersWithRole = allUsers.stream()
//                .filter(user -> hasRole(user, roleName))
//                .collect(Collectors.toList());
//        return usersWithRole;
//    }
//
//    private boolean hasRole(UserRepresentation user, String roleName) {
//        Map<String, List<String>> attributes = user.getAttributes();
//        if (attributes != null) {
//            List<String> roles = attributes.get("role");
//            return roles != null && roles.contains(roleName);
//        } else {
//            return false;
//        }
//    }
//
////    public boolean updatePassword(String email, String currentPassword, String newPassword) {
////        try {
////            String userId = KeycloakConfig.getKeycloakInstance().realm("CogniCrqfters").users().search(email).get(0).getId();
////            CredentialRepresentation newCredential = new CredentialRepresentation();
////            newCredential.setType(CredentialRepresentation.PASSWORD);
////            newCredential.setValue(newPassword);
////            newCredential.setTemporary(false);
////            KeycloakConfig.getKeycloakInstance().realm("CogniCrafters").users().get(userId).resetPassword(newCredential);
////            return true;
////        } catch (Exception e) {
////            return false;
////        }
////    }
//public boolean updatePassword(String email, String currentPassword, String newPassword) {
//    try {
//        Keycloak keycloak = KeycloakConfig.getKeycloakInstance();
//        UsersResource usersResource = keycloak.realm("CogniCrafters").users();
//        List<UserRepresentation> users = usersResource.search(email);
//        if (users.isEmpty()) {
//            return false;
//        }
//        UserRepresentation user = users.get(0);
//        UserResource userResource = usersResource.get(user.getId());
//
//        if (!verifyCurrentPassword(userResource, currentPassword)) {
//            return false;
//        }
//        CredentialRepresentation newCredential = new CredentialRepresentation();
//        newCredential.setType(CredentialRepresentation.PASSWORD);
//        newCredential.setValue(newPassword);
//        newCredential.setTemporary(false);
//        userResource.resetPassword(newCredential);
//        return true;
//    } catch (Exception e) {
//        return false;
//    }
//}
//    public boolean forgotPassword(String email) {
//        try {
//            UsersResource usersResource = KeycloakConfig.getUsersResource();
//            List<UserRepresentation> users = usersResource.search(email, true);
//
//            if (users.isEmpty()) {
//                System.out.println("Aucun utilisateur trouvé avec cet email : " + email);
//                return false;
//            }
//
//            UserResource userResource = usersResource.get(users.get(0).getId());
//            userResource.executeActionsEmail(Collections.singletonList("UPDATE_PASSWORD"));
//
//            System.out.println("Email de réinitialisation envoyé avec succès à : " + email);
//            return true;
//        } catch (Exception e) {
//            e.printStackTrace();
//            System.out.println("Échec de l'envoi de l'email de réinitialisation : " + email);
//            return false;
//        }
//    }
//
//private boolean verifyCurrentPassword(UserResource userResource, String currentPassword) {
//    try {
//
//        Keycloak keycloak = KeycloakBuilder.builder()
//                .serverUrl("http://localhost:8080")
//                .realm("CogniCrafters")
//                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
//                .clientId(clientId)
//                .clientSecret(clientSecret)
//                .username(userResource.toRepresentation().getUsername())
//                .password(currentPassword)
//                .resteasyClient(org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder.newBuilder()
//                        .build())
//                .build();
//
//        AccessTokenResponse response = keycloak.tokenManager().getAccessToken();
//        return response != null ;
//    } catch (Exception e) {
//        System.out.println("Waaaaa: ");
//        return false;
//    }
//    }
//
//    public void updateUserAttributes(String userId, Map<String, List<String>> attributesToUpdate) {
//        UsersResource usersResource = KeycloakConfig.getUsersResource();
//        UserResource userResource = usersResource.get(userId);
//        UserRepresentation userRepresentation = userResource.toRepresentation();
//        Map<String, List<String>> updatedAttributes = userRepresentation.getAttributes();
//        updatedAttributes.putAll(attributesToUpdate);
//        userRepresentation.setAttributes(updatedAttributes);
//        userResource.update(userRepresentation);
//        System.out.println("Attributs de l'utilisateur mis à jour avec succès");
//    }
//
//    public List<UserSessionRepresentation> getUserSessions(String realmName, String userId) {
//        Keycloak keycloak = KeycloakConfig.getKeycloakInstance();
//        UsersResource usersResource = keycloak.realm(realmName).users();
//        UserResource userResource = usersResource.get(userId);
//        List<UserSessionRepresentation> userSessions = userResource.getUserSessions();
//
//        return userSessions;
//    }
//
//    public boolean disableUser(String userId) {
//        try {
//            UsersResource usersResource = KeycloakConfig.getUsersResource();
//            UserResource userResource = usersResource.get(userId);
//            UserRepresentation userRepresentation = userResource.toRepresentation();
//            userRepresentation.setEnabled(false);
//            userResource.update(userRepresentation);
//            System.out.println("User disabled successfully with ID: " + userId);
//            return true;
//        } catch (Exception e) {
//            e.printStackTrace();
//            System.out.println("Failed to disable user with ID: " + userId);
//            return false;
//        }
//    }
//
//    public boolean enableuser(String userId) {
//        try {
//            UsersResource usersResource = KeycloakConfig.getUsersResource();
//            UserResource userResource = usersResource.get(userId);
//            UserRepresentation userRepresentation = userResource.toRepresentation();
//            userRepresentation.setEnabled(true);
//            userResource.update(userRepresentation);
//            System.out.println("User disabled successfully with ID: " + userId);
//            return true;
//        } catch (Exception e) {
//            e.printStackTrace();
//            System.out.println("Failed to disable user with ID: " + userId);
//            return false;
//        }
//    }
//    public boolean isUserEnabled(String userId) {
//        UsersResource usersResource = KeycloakConfig.getUsersResource();
//        UserResource userResource = usersResource.get(userId);
//        UserRepresentation userRepresentation = userResource.toRepresentation();
//        return userRepresentation.isEnabled();
//    }
//    private String getAccessToken(LoginResponse loginResponse) {
//        return loginResponse.getAccess_token();
//    }
//
//
//}
//

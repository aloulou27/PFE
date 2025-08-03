package com.ali.user.Service;

import com.ali.user.Model.Utilisateur;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

public interface Userservice {

    void createUser(Utilisateur newUserRecord);
    void sendVerificationEmail(String userId);
    void deleteUser(String userId);
    void forgotPassword(String username);
    UserResource getUser(String userId);

    List<RoleRepresentation> getUserRoles(String userId);

    void updateUser(String id, Utilisateur updatedUser);
//    List<GroupRepresentation> getUserGroups(String userId);
void updateUserAttributes(String userId, Map<String, String> updatedAttributes);

    void updatePassword(String id, String newPassword);


}

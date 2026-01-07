package com.fotonhanh.service;

import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.ChangePasswordDTO;
import com.fotonhanh.model.TokenResponse;
import jakarta.servlet.http.HttpServletRequest;
import com.fotonhanh.model.TokenResponse;

public interface AuthService {
     String register(String username, String email, String password);
     String registerByAdmin(String username, String email, String password);
     TokenResponse login(String usernameOrEmail, String password);

     TokenResponse getNewAccessToken(String refreshToken);

     void logout(String token);

     String generateGoogleAuthUrl(HttpServletRequest request);

     TokenResponse authenticateAndFetchProfile(String code,String state);


     void forgotPassword(String email);

     void resetPassword(String newPassword, String token);
     UserEntity getCurrentUserOrNull();
     UserEntity requireUser();          // throw 401 nếu null
     boolean hasRole(String roleName);

     String activeAccount(String token);

     void changePassword(ChangePasswordDTO payload, String token);
}

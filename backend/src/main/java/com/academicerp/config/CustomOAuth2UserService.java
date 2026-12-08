package com.academicerp.config;

import com.academicerp.entity.Role;
import com.academicerp.entity.User;
import com.academicerp.repository.StudentRepository;
import com.academicerp.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

import java.util.Optional;

/**
 * Called by Spring Security right after Google confirms who the user is.
 *
 * 1. Ask Google for the user's profile (super.loadUser).
 * 2. Look up the Google email in our "users" table.
 * 3. Unknown / inactive email -> login is refused (the user never gets a session).
 * 4. Known email -> return an AppUserPrincipal with the role from our database.
 */
@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger log = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public CustomOAuth2UserService(UserRepository userRepository, StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User googleUser = super.loadUser(userRequest);

        String email = googleUser.getAttribute("email");
        Object emailVerified = googleUser.getAttribute("email_verified");

        if (email == null || email.isBlank()) {
            throw loginError("email_missing", "Google did not share an email address.");
        }
        if (Boolean.FALSE.equals(emailVerified)) {
            throw loginError("email_not_verified", "The Google email address is not verified.");
        }

        // Read from the database. A database failure becomes a clear login error, not a 500.
        Optional<User> userResult;
        boolean hasStudentProfile = false;
        try {
            userResult = userRepository.findByEmailIgnoreCase(email);
            if (userResult.isPresent() && userResult.get().getRole() == Role.STUDENT) {
                hasStudentProfile = studentRepository.findByUser_UserId(userResult.get().getUserId()).isPresent();
            }
        } catch (DataAccessException | TransactionException ex) {
            log.error("Database error during login: {}", ex.getMessage());
            throw loginError("database_unavailable", "Database is not available.");
        }

        if (userResult.isEmpty()) {
            log.warn("Login refused for unregistered email {}", email);
            throw loginError("unregistered_user", "This Google account is not registered in Academic ERP.");
        }

        User user = userResult.get();
        if (!user.isActive()) {
            throw loginError("inactive_user", "This account has been deactivated.");
        }
        if (user.getRole() == Role.STUDENT && !hasStudentProfile) {
            throw loginError("profile_missing", "No student profile is linked to this account.");
        }

        log.info("Login successful for {} with role {}", user.getEmail(), user.getRole());
        return new AppUserPrincipal(user.getUserId(), user.getEmail(), user.getFullName(),
                user.getRole(), googleUser.getAttributes());
    }

    private OAuth2AuthenticationException loginError(String code, String description) {
        return new OAuth2AuthenticationException(new OAuth2Error(code, description, null), description);
    }
}

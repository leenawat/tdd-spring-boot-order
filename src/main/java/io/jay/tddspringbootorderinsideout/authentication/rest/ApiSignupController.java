package io.jay.tddspringbootorderinsideout.authentication.rest;

import io.jay.tddspringbootorderinsideout.authentication.domain.User;
import io.jay.tddspringbootorderinsideout.authentication.domain.UserRole;
import io.jay.tddspringbootorderinsideout.authentication.rest.dto.SignupRequestDto;
import io.jay.tddspringbootorderinsideout.authentication.rest.dto.TokenResponse;
import io.jay.tddspringbootorderinsideout.authentication.store.UserStore;
import io.jay.tddspringbootorderinsideout.share.token.EndpointAccessTokenGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
public class ApiSignupController {

    private static final Logger logger = LoggerFactory.getLogger(ApiSignupController.class);

    private final UserStore userStore;
    private final PasswordEncoder passwordEncoder;
    private final EndpointAccessTokenGenerator endpointAccessTokenGenerator;

    public ApiSignupController(UserStore userStore, PasswordEncoder passwordEncoder, EndpointAccessTokenGenerator endpointAccessTokenGenerator) {
        this.userStore = userStore;
        this.passwordEncoder = passwordEncoder;
        this.endpointAccessTokenGenerator = endpointAccessTokenGenerator;
    }

    @PostMapping("/api/signup")
    public TokenResponse apiSignup(@RequestBody SignupRequestDto signupRequestDto) {
        logger.info("Attempting to signup user with email: {}", signupRequestDto.getEmail());
        
        // DEBUG: Check if user already exists before attempting to insert
        try {
            User existingUser = userStore.getUserByEmail(signupRequestDto.getEmail());
            logger.warn("User with email {} already exists! This should cause a constraint violation.", signupRequestDto.getEmail());
        } catch (Exception e) {
            logger.info("No existing user found with email: {}, proceeding with signup", signupRequestDto.getEmail());
        }
        
        logger.info("Attempting to save user to database...");
        User savedUser = userStore.addUser(User.builder()
                .name(signupRequestDto.getUsername())
                .email(signupRequestDto.getEmail())
                .password(passwordEncoder.encode(signupRequestDto.getPassword()))
                .roles(Collections.singletonList(UserRole.ROLE_USER))
                .build());

        logger.info("Successfully saved user with email: {}", signupRequestDto.getEmail());
        
        return TokenResponse.builder()
                .accessToken(endpointAccessTokenGenerator.createAccessToken(savedUser.getEmail(), savedUser.getRolesAsString()))
                .refreshToken(endpointAccessTokenGenerator.createRefreshToken(savedUser.getEmail(), savedUser.getRolesAsString()))
                .build();
    }
}
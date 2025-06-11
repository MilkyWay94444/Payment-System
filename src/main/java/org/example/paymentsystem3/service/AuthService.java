package org.example.paymentsystem3.service;

import lombok.RequiredArgsConstructor;
import org.example.paymentsystem3.mapper.AuthMapper;
import org.example.paymentsystem3.model.dto.request.AuthRequestDto;
import org.example.paymentsystem3.model.dto.request.LoginRequestDto;
import org.example.paymentsystem3.model.dto.response.LoginResponseDto;
import org.example.paymentsystem3.model.entity.UserEntity;
import org.example.paymentsystem3.model.enums.UserRole;
import org.example.paymentsystem3.model.enums.UserStatus;
import org.example.paymentsystem3.util.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final AuthMapper authMapper;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    /**
     * Authenticates a user and returns a JWT token
     *
     * @param loginRequest the login request containing username and password
     * @return a response containing the JWT token and user information
     */
    @Transactional
    public LoginResponseDto login(LoginRequestDto loginRequest) {
        try {
            // Authenticate the user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // Get the user details
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // Update last login date
            userService.updateLastLoginDate(userDetails.getUsername());

            // Get the user entity
            UserEntity user = userService.findByUsername(userDetails.getUsername());

            // Generate token
            String token = jwtUtil.generateToken(userDetails);

            // Create response
            LoginResponseDto response = authMapper.toLoginResponse(user);
            response.setToken(token);

            return response;
        } catch (AuthenticationException e) {
            throw new RuntimeException("Invalid username or password", e);
        }
    }

    /**
     * Registers a new user and returns a JWT token
     *
     * @param registerRequest the registration request
     * @return a response containing the JWT token and user information
     */
    @Transactional
    public LoginResponseDto register(AuthRequestDto registerRequest) {
        // Check if user identifier is already taken
        if (userService.findByUserIdentifier(registerRequest.getUserIdentifier()).isPresent()) {
            throw new org.example.paymentsystem3.exception.AuthException("User identifier already exists: " + registerRequest.getUserIdentifier());
        }

        // Create the user
        UserRole role = registerRequest.getRole() != null ? registerRequest.getRole() : UserRole.USER;
        UserEntity user;
        try {
            user = userService.create(
                    registerRequest.getUsername(),
                    registerRequest.getPassword(),
                    role,
                    registerRequest.getUserIdentifier()
            );
        } catch (RuntimeException e) {
            // If the exception is about username already existing, throw an AuthException
            if (e.getMessage() != null && e.getMessage().contains("Username already exists")) {
                throw new org.example.paymentsystem3.exception.AuthException("Username already exists: " + registerRequest.getUsername());
            }
            // Otherwise, rethrow the original exception
            throw e;
        }

        // Load user details for token generation
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());

        // Generate token
        String token = jwtUtil.generateToken(userDetails);

        // Create response
        LoginResponseDto response = authMapper.toLoginResponse(user);
        response.setToken(token);

        return response;
    }

    /**
     * Validates a JWT token
     *
     * @param token the JWT token to validate
     * @return true if the token is valid, false otherwise
     */
    public void validateToken(String token) {
        String username = jwtUtil.extractUsername(token);
        if (username == null) {
            throw new RuntimeException("Invalid token");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        if (!jwtUtil.validateToken(token, userDetails)) {
            throw new RuntimeException("Invalid or expired token");
        }
    }
}

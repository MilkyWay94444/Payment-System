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
    private final org.example.paymentsystem3.repository.CustomerRepository customerRepository;


    @Transactional
    public LoginResponseDto login(LoginRequestDto loginRequest) {
        try {

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );


            UserDetails userDetails = (UserDetails) authentication.getPrincipal();


            userService.updateLastLoginDate(userDetails.getUsername());


            UserEntity user = userService.findByUsername(userDetails.getUsername());


            String token = jwtUtil.generateToken(userDetails);


            LoginResponseDto response = authMapper.toLoginResponse(user);
            response.setToken(token);

            return response;
        } catch (AuthenticationException e) {
            throw new org.example.paymentsystem3.exception.AuthException("auth.credentials.invalid");
        }
    }


    @Transactional
    public LoginResponseDto register(AuthRequestDto registerRequest) {

        if (userService.findByUserIdentifier(registerRequest.getUserIdentifier()).isPresent()) {
            throw new org.example.paymentsystem3.exception.AuthException("user.identifier.exists");
        }

        //sdes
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

            if (e.getMessage() != null && e.getMessage().contains("Username already exists")) {
                throw new org.example.paymentsystem3.exception.AuthException("user.username.exists");
            }

            throw e;
        }


        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());


        String token = jwtUtil.generateToken(userDetails);


        LoginResponseDto response = authMapper.toLoginResponse(user);
        response.setToken(token);

        return response;
    }


    public void validateToken(String token) {
        String username = jwtUtil.extractUsername(token);
        if (username == null) {
            throw new org.example.paymentsystem3.exception.AuthException("auth.token.invalid");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        if (!jwtUtil.validateToken(token, userDetails)) {
            throw new org.example.paymentsystem3.exception.AuthException("auth.token.expired");
        }
    }
}

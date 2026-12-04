package com.basespringboot.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.basespringboot.dto.AuthResponse;
import com.basespringboot.dto.LoginRequest;
import com.basespringboot.dto.RegisterRequest;
import com.basespringboot.entity.AppUser;
import com.basespringboot.exception.DuplicateResourceException;
import com.basespringboot.repository.AppUserRepository;
import com.basespringboot.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (repository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Username already taken");
        }
        AppUser user = new AppUser(null, request.username(), passwordEncoder.encode(request.password()), "USER");
        repository.save(user);

        return new AuthResponse(jwtService.generateToken(user.getUsername(), user.getRole()));
    }

    public AuthResponse login(LoginRequest request) {
        // Lance BadCredentialsException si les identifiants sont faux
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        AppUser user = repository.findByUsername(request.username()).orElseThrow();
        return new AuthResponse(jwtService.generateToken(user.getUsername(), user.getRole()));
    }
}

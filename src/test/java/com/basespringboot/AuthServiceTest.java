package com.basespringboot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.basespringboot.service.AuthService;
import com.basespringboot.dto.AuthResponse;
import com.basespringboot.dto.LoginRequest;
import com.basespringboot.dto.RegisterRequest;
import com.basespringboot.entity.AppUser;
import com.basespringboot.exception.DuplicateResourceException;
import com.basespringboot.repository.AppUserRepository;
import com.basespringboot.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService service;

    @Test
    void register_hashesPassword_savesUser_andReturnsToken() {
        when(repository.existsByUsername("arthur")).thenReturn(false);
        when(passwordEncoder.encode("motdepasse123")).thenReturn("HASH");
        when(jwtService.generateToken("arthur", "USER")).thenReturn("jwt-token");

        AuthResponse result = service.register(new RegisterRequest("arthur", "motdepasse123"));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("arthur");
        assertThat(captor.getValue().getPassword()).isEqualTo("HASH");   // jamais le mot de passe en clair
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
        assertThat(result.token()).isEqualTo("jwt-token");
    }

    @Test
    void register_throwsDuplicate_whenUsernameTaken() {
        when(repository.existsByUsername("arthur")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterRequest("arthur", "motdepasse123")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void login_returnsToken_whenCredentialsValid() {
        AppUser user = new AppUser(1L, "arthur", "HASH", "USER");
        when(repository.findByUsername("arthur")).thenReturn(Optional.of(user));
        when(jwtService.generateToken("arthur", "USER")).thenReturn("jwt-token");

        AuthResponse result = service.login(new LoginRequest("arthur", "motdepasse123"));

        verify(authenticationManager).authenticate(any());
        assertThat(result.token()).isEqualTo("jwt-token");
    }

    @Test
    void login_propagatesBadCredentials_andGeneratesNoToken() {
        doThrow(new BadCredentialsException("bad")).when(authenticationManager).authenticate(any());

        assertThatThrownBy(() -> service.login(new LoginRequest("arthur", "mauvais")))
                .isInstanceOf(BadCredentialsException.class);
        verify(jwtService, never()).generateToken(any(), any());
    }
}
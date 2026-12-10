package com.nouha.medibook.auth;

import com.nouha.medibook.exception.ConflictException;
import com.nouha.medibook.security.JwtService;
import com.nouha.medibook.user.User;
import com.nouha.medibook.user.UserRepository;
import com.nouha.medibook.user.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock JwtService jwtService;
    @InjectMocks AuthService authService;

    @Test
    void register_shouldSavePatient_whenRegisterRequestIsValid() {

        when(passwordEncoder.encode("pass123")).thenReturn("HASHED");
        var request = new RegisterRequest("  Oussama", "   Tounsi ",
                " OuSSama@gMAil.com","pass123", "20225511");

        authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User savedUser = captor.getValue();
        assertEquals("Oussama", savedUser.getFirstname());
        assertEquals("Tounsi", savedUser.getLastname());
        assertEquals("oussama@gmail.com", savedUser.getEmail());
        assertEquals("HASHED", savedUser.getPassword());
        assertEquals("20225511", savedUser.getPhoneNumber());
        assertEquals(UserRole.PATIENT,  savedUser.getRole());
    }

    @Test
    void register_shouldThrowConflict_whenEmailAlreadyUsed() {

        when(userRepository.existsByEmail("oussama@gmail.com")).thenReturn(true);
        var request = new RegisterRequest("  Oussama", "   Tounsi ",
                " OuSSama@gMAil.com","pass123", "20225511");

        assertThrows(ConflictException.class, () -> authService.register(request));

        verify(userRepository, never()).save(any());
    }

    @Test
    void authenticate_shouldReturnToken_whenCredentialsAreValid() {
        User user = User.builder().role(UserRole.PATIENT).build();
        Authentication auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        when(authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken("oussama@gmail.com", "pass123")))
                .thenReturn(auth);
        when(jwtService.generateToken(user)).thenReturn("token");
        var request = new AuthenticationRequest(" OuSSama@gMAil.com", "pass123");

        var response = authService.authenticate(request);

        assertEquals("token", response.jwtToken());
    }

    @Test
    void authenticate_shouldThrowBadCredentials_whenCredentialsAreInvalid() {

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));
        var request = new AuthenticationRequest("a@x.tn", "wrong");

        assertThrows(BadCredentialsException.class,
                () -> authService.authenticate(request));

        verify(jwtService, never()).generateToken(any());
    }
}
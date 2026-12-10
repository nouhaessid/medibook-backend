package com.nouha.medibook.auth;

import com.nouha.medibook.exception.ConflictException;
import com.nouha.medibook.security.JwtService;
import com.nouha.medibook.user.User;
import com.nouha.medibook.user.UserRepository;
import com.nouha.medibook.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public void register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)){
            throw new ConflictException("Email already used");
        }

        String phone = request.phoneNumber();

        var user = User.builder()
                .firstname(request.firstname().trim())
                .lastname(request.lastname().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .phoneNumber(phone == null || phone.isBlank() ? null : phone)
                .role(UserRole.PATIENT)
                .build();
        userRepository.save(user);

    }

    public AuthenticationResponse authenticate(AuthenticationRequest request){

        String email = request.email().trim().toLowerCase();

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        var jwtToken = jwtService.generateToken((User)auth.getPrincipal());
        return new AuthenticationResponse(jwtToken);
    }

}

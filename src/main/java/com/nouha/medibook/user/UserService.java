package com.nouha.medibook.user;

import com.nouha.medibook.exception.BadRequestException;
import com.nouha.medibook.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;


    public UserResponse getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .map(userMapper::toUserResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No User found with this email: " + email));
    }

    public void updateCurrentUser(String email, UpdateProfileRequest request) {
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No User found with this email: " + email));
        currentUser.setFirstname(request.firstname().trim());
        currentUser.setLastname(request.lastname().trim());
        String phone = request.phoneNumber();
        currentUser.setPhoneNumber(phone == null || phone.isBlank() ? null : phone);
        userRepository.save(currentUser);
    }

    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No User found with this email: " + email));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())){
            throw new BadRequestException("Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    public Page<UserResponse> getUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return userRepository.findAll(pageable)
                .map(userMapper::toUserResponse);
    }


}